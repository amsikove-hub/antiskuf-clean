"""Private authenticated HTTPS upstream for ANTISKUF. Run behind a TLS reverse proxy.
Configure OPENAI_API_KEY, OPENAI_MODEL and ANTISKUF_ACCESS_TOKEN in server secrets.
This is a single-operator prototype, not public multi-user authentication.
"""
import os, hmac, json, time, threading
from collections import deque
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.request import Request, urlopen
from urllib.error import URLError

INSTRUCTIONS = ("Ты ИИ-помощник приложения АНТИСКУФ. Отвечай на русском, "
                "дружелюбно и понятно на общие и спортивные вопросы. "
                "Не выдумывай данные пользователя, диагнозы или показания датчиков. "
                "При опасных симптомах рекомендуй экстренную помощь, не назначай лечение. "
                "Ответ должен быть удобным для голосового озвучивания.")
lock = threading.Lock()
recent = deque()

def model_answer(question):
    data = json.dumps({"model": os.environ["OPENAI_MODEL"], "instructions": INSTRUCTIONS,
                       "input": question, "max_output_tokens": 1200, "store": False}).encode()
    req = Request("https://api.openai.com/v1/responses", data=data, headers={
        "Authorization": "Bearer " + os.environ["OPENAI_API_KEY"],
        "Content-Type": "application/json"}, method="POST")
    with urlopen(req, timeout=35) as res:
        raw = res.read(1024*1024+1)
        if len(raw)>1024*1024: raise ValueError("oversized response")
        payload = json.loads(raw)
    answer = "\n".join(c.get("text", "") for item in payload.get("output", [])
                       if item.get("type") == "message"
                       for c in item.get("content", []) if c.get("type") == "output_text").strip()
    if not answer or len(answer)>10000: raise ValueError("invalid answer")
    return answer

class Handler(BaseHTTPRequestHandler):
    def log_message(self, fmt, *args):
        pass
    def reply(self, status, payload):
        raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type","application/json; charset=utf-8")
        self.send_header("Cache-Control","no-store")
        self.send_header("Content-Length",str(len(raw)))
        self.end_headers()
        self.wfile.write(raw)
    def do_POST(self):
        if self.path != "/ask": return self.reply(404, {"error":"not found"})
        expected = "Bearer " + os.environ["ANTISKUF_ACCESS_TOKEN"]
        if not hmac.compare_digest(self.headers.get("Authorization","").encode(),expected.encode()):
            return self.reply(401,{"error":"unauthorized"})
        try:
            n=int(self.headers.get("Content-Length","0"))
            if not 0<n<=12000: return self.reply(400,{"error":"invalid size"})
            self.connection.settimeout(10)
            value=json.loads(self.rfile.read(n))
            q=value.get("question","")
            if not isinstance(q,str) or not q.strip() or len(q)>2000:
                return self.reply(400,{"error":"invalid question"})
        except (ValueError,TypeError,AttributeError,OSError):
            return self.reply(400,{"error":"invalid request"})
        with lock:
            now=time.monotonic()
            while recent and recent[0]<=now-60: recent.popleft()
            if len(recent)>=12: return self.reply(429,{"error":"rate limit"})
            recent.append(now)
        try:
            self.reply(200,{"answer":model_answer(q.strip())})
        except (URLError,ValueError,KeyError,OSError):
            self.reply(502,{"error":"model unavailable"})

if __name__=="__main__":
    for key in ("OPENAI_API_KEY","OPENAI_MODEL","ANTISKUF_ACCESS_TOKEN"):
        if not os.environ.get(key): raise SystemExit("Missing "+key)
    if len(os.environ["ANTISKUF_ACCESS_TOKEN"])<32: raise SystemExit("Access token too short")
    ThreadingHTTPServer(("127.0.0.1",int(os.environ.get("PORT","8080"))),Handler).serve_forever()
