package com.instinct.videorecorder;

/* loaded from: classes.dex */
public final class HaarFace {
    private final int[] featRects;
    private final int[] rectH;
    private final int[] rectOffset;
    private final int[] rectW;
    private final float[] rectWeight;
    private final int[] rectX;
    private final int[] rectY;
    private final float[] stageThreshold;
    private final int[][] weakFeature;
    private final float[][] weakLeft;
    private final float[][] weakRight;
    private final float[][] weakThreshold;
    private final int winH;
    private final int winW;
    public static int NORM_MODE = 1;
    public static int MIN_COUNT = 3;
    public static boolean INVERT = false;
    public static int rawHits = 0;

    /* loaded from: classes.dex */
    public static final class Box {
        public final int h;
        public final float score;
        public final int w;
        public final int x;
        public final int y;

        Box(int i, int i2, int i3, int i4, float f) {
            this.x = i;
            this.y = i2;
            this.w = i3;
            this.h = i4;
            this.score = f;
        }

        public java.lang.String toString() {
            return this.x + "," + this.y + " " + this.w + "x" + this.h;
        }
    }

    private HaarFace(int i, int i2, float[] fArr, int[][] iArr, float[][] fArr2, float[][] fArr3, float[][] fArr4, int[] iArr2, int[] iArr3, int[] iArr4, int[] iArr5, int[] iArr6, int[] iArr7, float[] fArr5) {
        this.winW = i;
        this.winH = i2;
        this.stageThreshold = fArr;
        this.weakFeature = iArr;
        this.weakThreshold = fArr2;
        this.weakLeft = fArr3;
        this.weakRight = fArr4;
        this.featRects = iArr2;
        this.rectOffset = iArr3;
        this.rectX = iArr4;
        this.rectY = iArr5;
        this.rectW = iArr6;
        this.rectH = iArr7;
        this.rectWeight = fArr5;
    }

    public static com.instinct.videorecorder.HaarFace loadFromAssets(android.content.res.AssetManager assetManager, java.lang.String str) throws java.io.IOException {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(assetManager.open(str), "UTF-8"));
        char[] cArr = new char[65536];
        while (true) {
            int read = bufferedReader.read(cArr);
            if (read <= 0) {
                bufferedReader.close();
                return parse(sb.toString());
            }
            sb.append(cArr, 0, read);
        }
    }

    public static com.instinct.videorecorder.HaarFace parse(java.lang.String str) {
        java.util.ArrayList arrayList;
        int parseInt = java.lang.Integer.parseInt(tag(str, "<width>", "</width>").trim());
        int parseInt2 = java.lang.Integer.parseInt(tag(str, "<height>", "</height>").trim());
        java.lang.String between = between(str, "<features>", "</features>");
        java.util.ArrayList arrayList2 = new java.util.ArrayList();
        java.util.ArrayList arrayList3 = new java.util.ArrayList();
        java.util.ArrayList arrayList4 = new java.util.ArrayList();
        java.util.ArrayList arrayList5 = new java.util.ArrayList();
        int i = 0;
        while (true) {
            int indexOf = between.indexOf("<rects>", i);
            if (indexOf < 0) {
                break;
            }
            java.util.ArrayList arrayList6 = arrayList2;
            int i2 = parseInt;
            int i3 = parseInt2;
            java.util.ArrayList arrayList7 = arrayList3;
            java.util.ArrayList arrayList8 = arrayList4;
            java.util.ArrayList arrayList9 = arrayList5;
            int indexOf2 = between.indexOf("</rects>", indexOf);
            java.lang.String substring = between.substring(indexOf + 7, indexOf2);
            arrayList9.add(java.lang.Integer.valueOf(arrayList6.size()));
            int i4 = 0;
            int i5 = 0;
            while (true) {
                int indexOf3 = substring.indexOf("<_>", i4);
                if (indexOf3 < 0) {
                    break;
                }
                int indexOf4 = substring.indexOf("</_>", indexOf3);
                java.lang.String[] split = substring.substring(indexOf3 + 3, indexOf4).trim().split("\\s+");
                arrayList6.add(new int[]{java.lang.Integer.parseInt(split[0]), java.lang.Integer.parseInt(split[1]), java.lang.Integer.parseInt(split[2]), java.lang.Integer.parseInt(split[3])});
                arrayList7.add(java.lang.Float.valueOf(java.lang.Float.parseFloat(split[4])));
                i5++;
                i4 = indexOf4 + 4;
            }
            arrayList8.add(java.lang.Integer.valueOf(i5));
            i = indexOf2 + 8;
            arrayList4 = arrayList8;
            parseInt2 = i3;
            parseInt = i2;
            arrayList2 = arrayList6;
            arrayList5 = arrayList9;
            arrayList3 = arrayList7;
        }
        java.lang.String between2 = between(str, "<stages>", "</stages>");
        java.util.ArrayList arrayList10 = new java.util.ArrayList();
        java.util.ArrayList arrayList11 = new java.util.ArrayList();
        java.util.ArrayList arrayList12 = new java.util.ArrayList();
        java.util.ArrayList arrayList13 = new java.util.ArrayList();
        java.util.ArrayList arrayList14 = new java.util.ArrayList();
        int i6 = 0;
        while (true) {
            int indexOf5 = between2.indexOf("<stageThreshold>", i6);
            if (indexOf5 < 0) {
                break;
            }
            int i7 = parseInt;
            int i8 = parseInt2;
            int indexOf6 = between2.indexOf("</stageThreshold>", indexOf5);
            arrayList10.add(java.lang.Float.valueOf(java.lang.Float.parseFloat(between2.substring(indexOf5 + 16, indexOf6).trim())));
            int indexOf7 = between2.indexOf("<weakClassifiers>", indexOf6);
            int indexOf8 = between2.indexOf("</weakClassifiers>", indexOf7);
            java.lang.String substring2 = between2.substring(indexOf7, indexOf8);
            java.util.ArrayList arrayList15 = new java.util.ArrayList();
            java.util.ArrayList arrayList16 = new java.util.ArrayList();
            java.util.ArrayList arrayList17 = new java.util.ArrayList();
            java.lang.String str2 = between2;
            java.util.ArrayList arrayList18 = new java.util.ArrayList();
            java.util.ArrayList arrayList19 = arrayList10;
            int i9 = 0;
            while (true) {
                arrayList = arrayList3;
                int indexOf9 = substring2.indexOf("<internalNodes>", i9);
                if (indexOf9 < 0) {
                    break;
                }
                java.util.ArrayList arrayList20 = arrayList2;
                int indexOf10 = substring2.indexOf("</internalNodes>", indexOf9);
                java.lang.String[] split2 = substring2.substring(indexOf9 + 15, indexOf10).trim().split("\\s+");
                arrayList15.add(java.lang.Integer.valueOf(java.lang.Integer.parseInt(split2[2])));
                arrayList16.add(java.lang.Float.valueOf(java.lang.Float.parseFloat(split2[3])));
                int indexOf11 = substring2.indexOf("<leafValues>", indexOf10);
                int indexOf12 = substring2.indexOf("</leafValues>", indexOf11);
                java.lang.String[] split3 = substring2.substring(indexOf11 + 12, indexOf12).trim().split("\\s+");
                arrayList17.add(java.lang.Float.valueOf(java.lang.Float.parseFloat(split3[0])));
                arrayList18.add(java.lang.Float.valueOf(java.lang.Float.parseFloat(split3[1])));
                i9 = indexOf12 + 13;
                arrayList3 = arrayList;
                arrayList4 = arrayList4;
                arrayList5 = arrayList5;
                arrayList2 = arrayList20;
            }
            int size = arrayList15.size();
            int[] iArr = new int[size];
            float[] fArr = new float[size];
            java.util.ArrayList arrayList21 = arrayList4;
            float[] fArr2 = new float[size];
            java.util.ArrayList arrayList22 = arrayList5;
            float[] fArr3 = new float[size];
            java.util.ArrayList arrayList23 = arrayList2;
            for (int i10 = 0; i10 < size; i10++) {
                iArr[i10] = ((java.lang.Integer) arrayList15.get(i10)).intValue();
                fArr[i10] = ((java.lang.Float) arrayList16.get(i10)).floatValue();
                fArr2[i10] = ((java.lang.Float) arrayList17.get(i10)).floatValue();
                fArr3[i10] = ((java.lang.Float) arrayList18.get(i10)).floatValue();
            }
            arrayList11.add(iArr);
            arrayList12.add(fArr);
            arrayList13.add(fArr2);
            arrayList14.add(fArr3);
            i6 = indexOf8 + 18;
            parseInt2 = i8;
            parseInt = i7;
            between2 = str2;
            arrayList10 = arrayList19;
            arrayList3 = arrayList;
            arrayList4 = arrayList21;
            arrayList5 = arrayList22;
            arrayList2 = arrayList23;
        }
        int size2 = arrayList10.size();
        float[] fArr4 = new float[size2];
        int[][] iArr2 = new int[size2][];
        float[][] fArr5 = new float[size2][];
        float[][] fArr6 = new float[size2][];
        int i11 = parseInt2;
        float[][] fArr7 = new float[size2][];
        int i12 = parseInt;
        for (int i13 = 0; i13 < size2; i13++) {
            fArr4[i13] = ((java.lang.Float) arrayList10.get(i13)).floatValue();
            iArr2[i13] = (int[]) arrayList11.get(i13);
            fArr5[i13] = (float[]) arrayList12.get(i13);
            fArr6[i13] = (float[]) arrayList13.get(i13);
            fArr7[i13] = (float[]) arrayList14.get(i13);
        }
        int size3 = arrayList4.size();
        int[] iArr3 = new int[size3];
        int[] iArr4 = new int[size3];
        for (int i14 = 0; i14 < size3; i14++) {
            iArr3[i14] = ((java.lang.Integer) arrayList4.get(i14)).intValue();
            iArr4[i14] = ((java.lang.Integer) arrayList5.get(i14)).intValue();
        }
        int size4 = arrayList2.size();
        int[] iArr5 = new int[size4];
        int[] iArr6 = new int[size4];
        int[] iArr7 = new int[size4];
        int[] iArr8 = new int[size4];
        float[] fArr8 = new float[size4];
        for (int i15 = 0; i15 < size4; i15++) {
            int[] iArr9 = (int[]) arrayList2.get(i15);
            iArr5[i15] = iArr9[0];
            iArr6[i15] = iArr9[1];
            iArr7[i15] = iArr9[2];
            iArr8[i15] = iArr9[3];
            fArr8[i15] = ((java.lang.Float) arrayList3.get(i15)).floatValue();
        }
        return new com.instinct.videorecorder.HaarFace(i12, i11, fArr4, iArr2, fArr5, fArr6, fArr7, iArr3, iArr4, iArr5, iArr6, iArr7, iArr8, fArr8);
    }

    private static java.lang.String between(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        int indexOf = str.indexOf(str2);
        return str.substring(indexOf + str2.length(), str.indexOf(str3, str2.length() + indexOf));
    }

    private static java.lang.String tag(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        int indexOf = str.indexOf(str2);
        return str.substring(indexOf + str2.length(), str.indexOf(str3, str2.length() + indexOf));
    }

    public java.util.List<com.instinct.videorecorder.HaarFace.Box> detect(int[] iArr, int i, int i2, int i3) {
        return detect(iArr, i, i2, i3, java.lang.Math.min(i, i2));
    }

    public java.util.List<com.instinct.videorecorder.HaarFace.Box> detect(int[] iArr, int i, int i2, int i3, int i4) {
        int i5 = i + 1;
        int i6 = (i2 + 1) * i5;
        int[] iArr2 = new int[i6];
        long[] jArr = new long[i6];
        int i7 = 0;
        while (i7 < i2) {
            int i8 = i7 + 1;
            int i9 = i8 * i5;
            int i10 = i7 * i5;
            long j = 0;
            int i11 = 0;
            for (int i12 = 0; i12 < i; i12++) {
                int i13 = iArr[(i7 * i) + i12];
                i11 += i13;
                long j2 = i13;
                j += j2 * j2;
                int i14 = i9 + i12 + 1;
                int i15 = i10 + i12 + 1;
                iArr2[i14] = iArr2[i15] + i11;
                jArr[i14] = jArr[i15] + j;
            }
            i7 = i8;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList();
        int min = java.lang.Math.min(i4, java.lang.Math.min(i, i2));
        double d = i3 / this.winW;
        while (true) {
            int round = (int) java.lang.Math.round(this.winW * d);
            int round2 = (int) java.lang.Math.round(this.winH * d);
            if (round > min || round2 > min) {
                break;
            }
            int i16 = round < 60 ? 2 : 4;
            for (int i17 = 0; i17 + round2 <= i2; i17 += i16) {
                int i18 = 0;
                while (i18 + round <= i) {
                    int i19 = round2;
                    int i20 = round;
                    if (evaluate(iArr2, jArr, i5, i18, i17, round, i19)) {
                        arrayList.add(new com.instinct.videorecorder.HaarFace.Box(i18, i17, i20, i19, 1.0f));
                    }
                    i18 += i16;
                    round2 = i19;
                    round = i20;
                }
            }
            d *= 1.2d;
        }
        rawHits = arrayList.size();
        return merge(arrayList);
    }

    private boolean evaluate(int[] iArr, long[] jArr, int i, int i2, int i3, int i4, int i5) {
        int i6 = i3 + i5;
        int i7 = (i6 * i) + i2;
        int i8 = i7 + i4;
        int i9 = (i3 * i) + i2;
        int i10 = i9 + i4;
        int i11 = ((iArr[i8] - iArr[i10]) - iArr[i7]) + iArr[i9];
        long j = ((jArr[i8] - jArr[i10]) - jArr[i7]) + jArr[i9];
        double d = i4 * i5;
        double d2 = 1.0d / d;
        double d3 = i11 * d2;
        double d4 = (j * d2) - (d3 * d3);
        switch (NORM_MODE) {
            case 0:
                break;
            case 1:
                d2 *= d4 > 1.0d ? 1.0d / java.lang.Math.sqrt(d4) : 1.0d;
                break;
            case 2:
                d2 *= d4 > 0.0d ? 1.0d / java.lang.Math.sqrt(d4) : 0.0d;
                break;
            default:
                d2 = 1.0d / (d * 255.0d);
                break;
        }
        double d5 = i4 / this.winW;
        double d6 = i5 / this.winH;
        int i12 = 0;
        while (i12 < this.stageThreshold.length) {
            int[] iArr2 = this.weakFeature[i12];
            float[] fArr = this.weakThreshold[i12];
            float[] fArr2 = this.weakLeft[i12];
            float[] fArr3 = this.weakRight[i12];
            float f = 0.0f;
            int i13 = 0;
            while (i13 < iArr2.length) {
                int i14 = iArr2[i13];
                int[] iArr3 = iArr2;
                int i15 = this.featRects[i14];
                int i16 = i12;
                int i17 = this.rectOffset[i14];
                int i18 = 0;
                double d7 = 0.0d;
                while (i18 < i15) {
                    int i19 = i15;
                    int i20 = i17 + i18;
                    float[] fArr4 = fArr2;
                    float[] fArr5 = fArr3;
                    int round = (int) java.lang.Math.round(this.rectX[i20] * d5);
                    int round2 = (int) java.lang.Math.round(this.rectY[i20] * d6);
                    int i21 = i13;
                    float[] fArr6 = fArr;
                    int round3 = (int) java.lang.Math.round(this.rectW[i20] * d5);
                    double d8 = d5;
                    int round4 = (int) java.lang.Math.round(this.rectH[i20] * d6);
                    int i22 = i2 + round;
                    int i23 = i3 + round2;
                    int min = java.lang.Math.min(round3 + i22, i2 + i4);
                    int min2 = java.lang.Math.min(round4 + i23, i6);
                    if (min > i22 && min2 > i23) {
                        int i24 = min2 * i;
                        int i25 = i23 * i;
                        d7 += this.rectWeight[i20] * (((iArr[i24 + min] - iArr[min + i25]) - iArr[i24 + i22]) + iArr[i25 + i22]);
                    }
                    i18++;
                    i15 = i19;
                    fArr2 = fArr4;
                    fArr3 = fArr5;
                    fArr = fArr6;
                    i13 = i21;
                    d5 = d8;
                }
                double d9 = d5;
                int i26 = i13;
                float[] fArr7 = fArr;
                float[] fArr8 = fArr2;
                float[] fArr9 = fArr3;
                double d10 = d7 * d2;
                int cmp = d10 > ((double) fArr7[i26]) ? 1 : (d10 == ((double) fArr7[i26]) ? 0 : -1);
                f += (!INVERT ? cmp < 0 : cmp >= 0) ? fArr8[i26] : fArr9[i26];
                i13 = i26 + 1;
                iArr2 = iArr3;
                i12 = i16;
                fArr2 = fArr8;
                fArr3 = fArr9;
                fArr = fArr7;
                d5 = d9;
            }
            double d11 = d5;
            int i27 = i12;
            if (f < this.stageThreshold[i27]) {
                return false;
            }
            i12 = i27 + 1;
            d5 = d11;
        }
        return true;
    }

    private static boolean sameFace(com.instinct.videorecorder.HaarFace.Box box, com.instinct.videorecorder.HaarFace.Box box2) {
        double max = box.w / java.lang.Math.max(1, box2.w);
        if (max < 0.75d || max > 1.33d) {
            return false;
        }
        return java.lang.Math.abs((box.x + (box.w / 2)) - (box2.x + (box2.w / 2))) * 2 <= java.lang.Math.max(box.w, box2.w) && java.lang.Math.abs((box.y + (box.h / 2)) - (box2.y + (box2.h / 2))) * 2 <= java.lang.Math.max(box.h, box2.h);
    }

    private java.util.List<com.instinct.videorecorder.HaarFace.Box> merge(java.util.List<com.instinct.videorecorder.HaarFace.Box> list) {
        java.util.ArrayList arrayList;
        com.instinct.videorecorder.HaarFace.Box box;
        java.util.ArrayList arrayList2 = new java.util.ArrayList();
        java.util.ArrayList<com.instinct.videorecorder.HaarFace.Box> arrayList3 = new java.util.ArrayList(list);
        while (!arrayList3.isEmpty() && arrayList2.size() < 8) {
            int size = arrayList3.size();
            int[] iArr = new int[size];
            int i = 0;
            for (int i2 = 0; i2 < size; i2++) {
                for (int i3 = 0; i3 < size; i3++) {
                    if (i2 != i3 && sameFace((com.instinct.videorecorder.HaarFace.Box) arrayList3.get(i2), (com.instinct.videorecorder.HaarFace.Box) arrayList3.get(i3))) {
                        iArr[i2] = iArr[i2] + 1;
                    }
                }
            }
            int i4 = -1;
            int i5 = -1;
            for (int i6 = 0; i6 < size; i6++) {
                int i7 = iArr[i6];
                if (i7 > i5) {
                    i4 = i6;
                    i5 = i7;
                }
            }
            if (i4 < 0 || i5 + 1 < MIN_COUNT) {
                break;
            }
            com.instinct.videorecorder.HaarFace.Box box2 = (com.instinct.videorecorder.HaarFace.Box) arrayList3.get(i4);
            java.util.ArrayList arrayList4 = new java.util.ArrayList();
            long j = 0;
            long j2 = 0;
            long j3 = 0;
            long j4 = 0;
            for (com.instinct.videorecorder.HaarFace.Box box3 : arrayList3) {
                if (!sameFace(box2, box3)) {
                    arrayList = arrayList3;
                    box = box2;
                } else {
                    arrayList = arrayList3;
                    box = box2;
                    j += box3.x;
                    j2 += box3.y;
                    j3 += box3.w;
                    j4 += box3.h;
                    i++;
                    arrayList4.add(box3);
                }
                box2 = box;
                arrayList3 = arrayList;
            }
            java.util.ArrayList arrayList5 = arrayList3;
            if (i == 0) {
                break;
            }
            long j5 = i;
            arrayList2.add(new com.instinct.videorecorder.HaarFace.Box((int) (j / j5), (int) (j2 / j5), (int) (j3 / j5), (int) (j4 / j5), i));
            arrayList3 = arrayList5;
            arrayList3.removeAll(arrayList4);
        }
        return arrayList2;
    }

    private double overlap(com.instinct.videorecorder.HaarFace.Box box, com.instinct.videorecorder.HaarFace.Box box2) {
        int max = java.lang.Math.max(box.x, box2.x);
        int max2 = java.lang.Math.max(box.y, box2.y);
        int min = java.lang.Math.min(box.x + box.w, box2.x + box2.w);
        int min2 = java.lang.Math.min(box.y + box.h, box2.y + box2.h);
        if (min <= max || min2 <= max2) {
            return 0.0d;
        }
        double d = (min - max) * (min2 - max2);
        return d / (((box.w * box.h) + (box2.w * box2.h)) - d);
    }
}
