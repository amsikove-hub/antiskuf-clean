import os, json, unittest, threading, importlib
from unittest.mock import patch, MagicMock
from http.client import HTTPConnection
from http.server import ThreadingHTTPServer
import server

class GatewayTests(unittest.TestCase):
    def setUp(self):
        self.env=patch.dict(os.environ, {"ANTISKUF_ACCESS_TOKEN":"x"*40,"OPENAI_API_KEY":"test-only","OPENAI_MODEL":"test-model"})
        self.env.start()
        server.recent.clear()
        self.http=ThreadingHTTPServer(("127.0.0.1",0),server.Handler)
        self.thread=threading.Thread(target=self.http.serve_forever,daemon=True)
        self.thread.start()

    def tearDown(self):
        self.http.shutdown()
        self.http.server_close()
        self.thread.join()
        self.env.stop()

    def request(self, body, token="x"*40, path="/ask"):
        c=HTTPConnection("127.0.0.1",self.http.server_port,timeout=5)
        try:
            c.request("POST",path,body=json.dumps(body).encode(),headers={"Content-Type":"application/json","Authorization":"Bearer "+token})
            res=c.getresponse()
            return res.status,json.loads(res.read())
        finally:
            c.close()

    def test_valid_answer(self):
        with patch.object(server,"model_answer",return_value="Привет!") as model:
            self.assertEqual(self.request({"question":"Привет"}),(200,{"answer":"Привет!"}))
            model.assert_called_once_with("Привет")

    def test_invalid_token(self):
        with patch.object(server,"model_answer") as model:
            self.assertEqual(self.request({"question":"Привет"},token="wrong")[0],401)
            model.assert_not_called()

    def test_empty_or_invalid_question(self):
        with patch.object(server,"model_answer") as model:
            for body in [{"question":" "},{"question":123},{"question":"а"*2001},["not a question"]]:
                self.assertEqual(self.request(body)[0],400)
            model.assert_not_called()

    def test_model_failure(self):
        with patch.object(server,"model_answer",side_effect=ValueError("invalid response")):
            self.assertEqual(self.request({"question":"Привет"})[0],502)

    def test_rate_limit(self):
        with patch.object(server,"model_answer",return_value="ok") as model:
            for _ in range(12):
                self.assertEqual(self.request({"question":"test"})[0],200)
            self.assertEqual(self.request({"question":"test"})[0],429)
            self.assertEqual(model.call_count,12)

    def test_openai_response_extraction(self):
        upstream=MagicMock()
        upstream.__enter__.return_value.read.return_value=json.dumps({"output":[{"type":"message","content":[{"type":"output_text","text":"Ответ"}]}]}).encode()
        with patch.object(server,"urlopen",return_value=upstream) as req:
            self.assertEqual(server.model_answer("Вопрос"),"Ответ")
            request=req.call_args.args[0]
            payload=json.loads(request.data)
            self.assertEqual(payload["input"],"Вопрос")
            self.assertEqual(payload["model"],"test-model")
            self.assertFalse(payload["store"])

if __name__=="__main__":
    unittest.main()
