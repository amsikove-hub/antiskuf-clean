package com.antiskuf.app;
final class FitnessData {
 // FRIEND 2015, Kaminsky et al., Table 3. 25th, 50th, 75th percentiles.
 static final double[][] MEN={{40.1,48,55.2},{35.9,42.4,49.2},{31.9,37.8,45},{27.1,32.6,39.7},{23.7,28.2,34.5},{20.4,24.4,30.4}};
 static final double[][] WOMEN={{30.5,37.6,44.7},{25.3,30.2,36.1},{22.1,26.7,32.4},{19.9,23.4,27.6},{17.2,20,23.8},{15.6,18.3,20.8}};
 static double[] reference(int age,int sex){return age>=20&&age<80?(sex==0?MEN:WOMEN)[age/10-2]:null;}
 static String band(double v,double[] r){return v<r[0]?"Ниже 25-го процентиля":v<r[1]?"25–50-й процентиль":v<r[2]?"50–75-й процентиль":"75-й процентиль или выше";}
 static double rockport(int age,int sex,double kg,double min,double hr){return 132.853-0.0769*kg*2.20462262-0.3877*age+6.315*(sex==0?1:0)-3.2649*min-0.1565*hr;}
}
