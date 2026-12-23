package com.antiskuf.app;
final class CatalogNavigation {
 static boolean isBackSwipe(float dx,float maxVertical,long millis){return Float.isFinite(dx)&&Float.isFinite(maxVertical)&&dx>=80&&maxVertical>=0&&maxVertical<=45&&dx>=2.2f*maxVertical&&millis>=0&&millis<=900;}
}
