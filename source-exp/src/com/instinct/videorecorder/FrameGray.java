package com.instinct.videorecorder;

/* loaded from: classes.dex */
public final class FrameGray {
    private FrameGray() {
    }

    public static int[] nv21ToGray(byte[] bArr, int i, int i2, int i3, int i4, int[] iArr) {
        int i5;
        boolean z = i3 == 90 || i3 == 270;
        int i6 = z ? i2 : i;
        int i7 = z ? i : i2;
        int max = java.lang.Math.max(1, java.lang.Math.max(i6, i7) / java.lang.Math.max(1, i4));
        int max2 = java.lang.Math.max(1, i6 / max);
        int max3 = java.lang.Math.max(1, i7 / max);
        int[] iArr2 = new int[max2 * max3];
        for (int i8 = 0; i8 < max3; i8++) {
            int i9 = i8 * max;
            for (int i10 = 0; i10 < max2; i10++) {
                int i11 = i10 * max;
                if (i3 == 90) {
                    i5 = (i2 - 1) - i11;
                    i11 = i9;
                } else if (i3 == 270) {
                    i5 = i11;
                    i11 = (i - 1) - i9;
                } else if (i3 == 180) {
                    i11 = (i - 1) - i11;
                    i5 = (i2 - 1) - i9;
                } else {
                    i5 = i9;
                }
                if (i11 < 0) {
                    i11 = 0;
                }
                if (i5 < 0) {
                    i5 = 0;
                }
                if (i11 >= i) {
                    i11 = i - 1;
                }
                if (i5 >= i2) {
                    i5 = i2 - 1;
                }
                iArr2[(i8 * max2) + i10] = bArr[(i5 * i) + i11] & 255;
            }
        }
        iArr[0] = max2;
        iArr[1] = max3;
        return iArr2;
    }

    public static int[] nv21ToGrayWidth(byte[] bArr, int i, int i2, int i3, int i4, int[] iArr) {
        boolean z = i3 == 90 || i3 == 270;
        int i5 = z ? i2 : i;
        return nv21ToGray(bArr, i, i2, i3, java.lang.Math.max(1, java.lang.Math.max(i5, z ? i : i2) / java.lang.Math.max(1, java.lang.Math.round(i5 / java.lang.Math.max(1, i4)))), iArr);
    }

    public static byte[] uprightGray(byte[] bArr, int i, int i2, int i3, int[] iArr) {
        int i4;
        int i5;
        boolean z = i3 == 90 || i3 == 270;
        int i6 = z ? i2 : i;
        int i7 = z ? i : i2;
        byte[] bArr2 = new byte[i6 * i7];
        for (int i8 = 0; i8 < i7; i8++) {
            for (int i9 = 0; i9 < i6; i9++) {
                if (i3 == 90) {
                    i4 = (i2 - 1) - i9;
                    i5 = i8;
                } else if (i3 == 270) {
                    i5 = (i - 1) - i8;
                    i4 = i9;
                } else if (i3 == 180) {
                    i5 = (i - 1) - i9;
                    i4 = (i2 - 1) - i8;
                } else {
                    i4 = i8;
                    i5 = i9;
                }
                if (i5 < 0) {
                    i5 = 0;
                }
                if (i4 < 0) {
                    i4 = 0;
                }
                if (i5 >= i) {
                    i5 = i - 1;
                }
                if (i4 >= i2) {
                    i4 = i2 - 1;
                }
                bArr2[(i8 * i6) + i9] = bArr[(i4 * i) + i5];
            }
        }
        iArr[0] = i6;
        iArr[1] = i7;
        return bArr2;
    }

    public static int[] downscaleAvgRect(byte[] bArr, int i, int i2, int i3, int i4, int i5, int i6, int i7, int[] iArr) {
        char c;
        int i8;
        if (i5 <= 0) {
            c = 1;
            i8 = 0;
        } else {
            if (i6 > 0) {
                int max = java.lang.Math.max(1, java.lang.Math.round(i5 / java.lang.Math.max(1, i7)));
                int max2 = java.lang.Math.max(1, i5 / max);
                int max3 = java.lang.Math.max(1, i6 / max);
                int[] iArr2 = new int[max2 * max3];
                for (int i9 = 0; i9 < max3; i9++) {
                    int i10 = i4 + (i9 * max);
                    int min = java.lang.Math.min(i2, i10 + max);
                    for (int i11 = 0; i11 < max2; i11++) {
                        int i12 = i3 + (i11 * max);
                        int min2 = java.lang.Math.min(i, i12 + max);
                        int i13 = 0;
                        int i14 = 0;
                        for (int i15 = i10; i15 < min; i15++) {
                            int i16 = i15 * i;
                            for (int i17 = i12; i17 < min2; i17++) {
                                i14 += bArr[i16 + i17] & 255;
                                i13++;
                            }
                        }
                        iArr2[(i9 * max2) + i11] = i13 == 0 ? 0 : i14 / i13;
                    }
                }
                iArr[0] = max2;
                iArr[1] = max3;
                return iArr2;
            }
            c = 1;
            i8 = 0;
        }
        iArr[i8] = i8;
        iArr[c] = i8;
        return new int[i8];
    }

    public static int[] downscaleAvg(byte[] bArr, int i, int i2, int i3, int[] iArr) {
        return downscaleAvgRect(bArr, i, i2, 0, 0, i, i2, i3, iArr);
    }

    public static int[] nv21ToGraySmooth(byte[] bArr, int i, int i2, int i3, int i4, int[] iArr) {
        int i5;
        int min;
        int i6;
        int min2;
        int i7 = 270;
        int i8 = 90;
        boolean z = i3 == 90 || i3 == 270;
        int i9 = z ? i2 : i;
        int i10 = z ? i : i2;
        int max = java.lang.Math.max(1, java.lang.Math.round(i9 / java.lang.Math.max(1, i4)));
        int max2 = java.lang.Math.max(1, i9 / max);
        int max3 = java.lang.Math.max(1, i10 / max);
        int[] iArr2 = new int[max2 * max3];
        int i11 = 0;
        while (i11 < max3) {
            int i12 = 0;
            while (i12 < max2) {
                if (i3 == i8) {
                    i5 = i11 * max;
                    min = java.lang.Math.min(i, i5 + max);
                    i6 = java.lang.Math.max(0, i2 - ((i12 + 1) * max));
                    min2 = i2 - (i12 * max);
                } else if (i3 == i7) {
                    i5 = java.lang.Math.max(0, i - ((i11 + 1) * max));
                    min = i - (i11 * max);
                    i6 = i12 * max;
                    min2 = java.lang.Math.min(i2, i6 + max);
                } else if (i3 == 180) {
                    i5 = java.lang.Math.max(0, i - ((i12 + 1) * max));
                    min = i - (i12 * max);
                    i6 = java.lang.Math.max(0, i2 - ((i11 + 1) * max));
                    min2 = i2 - (i11 * max);
                } else {
                    i5 = i12 * max;
                    min = java.lang.Math.min(i, i5 + max);
                    i6 = i11 * max;
                    min2 = java.lang.Math.min(i2, i6 + max);
                }
                int i13 = 0;
                int i14 = 0;
                while (i6 < min2) {
                    int i15 = i6 * i;
                    for (int i16 = i5; i16 < min; i16++) {
                        i14 += bArr[i15 + i16] & 255;
                        i13++;
                    }
                    i6++;
                }
                iArr2[(i11 * max2) + i12] = i13 == 0 ? 0 : i14 / i13;
                i12++;
                i7 = 270;
                i8 = 90;
            }
            i11++;
            i7 = 270;
            i8 = 90;
        }
        iArr[0] = max2;
        iArr[1] = max3;
        return iArr2;
    }

    public static int meanLuma(int[] iArr) {
        if (iArr.length == 0) {
            return 0;
        }
        long j = 0;
        for (int i : iArr) {
            j += i;
        }
        return (int) (j / iArr.length);
    }
}
