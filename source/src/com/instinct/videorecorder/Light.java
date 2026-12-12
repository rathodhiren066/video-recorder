package com.instinct.videorecorder;

/**
 * Where the "it is too dark" line sits.
 *
 * He is blind, so this line is the only way he can know a room is too dark to record in. It used
 * to sit at 35 on the way in and 48 on the way out, on a 0 to 255 brightness scale. His own
 * readings show a lit room at 175 to 191 and a dim one at 53, so a line at 48 told him a room at
 * 53 was fine. It was not: a face at a fifth of full scale records as a dark, grainy picture.
 *
 * What a usable picture needs, in numbers rather than in somebody's opinion of a frame: a face
 * that sits around a third of full scale or better looks lit on a phone recording, and below
 * about 30 per cent it starts to look muddy and grainy, which is what the encoder's noise
 * reduction then smears. So the warning now starts at 80, which is just under a third, and it
 * clears at 95 so it does not flicker at the boundary. Both are far above his dim reading of 53
 * and far below his lit room, so neither reading can land on the wrong side of the line.
 *
 * The same reasoning applies when no face is found: the middle of the frame has to be brighter
 * before the app is willing to say "the light is fine, I just cannot see you".
 */
public final class Light {
    private Light() {
    }

    /** Face brightness below this turns the warning on. About 31 per cent of full scale. */
    public static final int DARK_ON_BELOW = 80;
    /** Face brightness above this turns it off again. About 37 per cent. */
    public static final int DARK_OFF_ABOVE = 95;
    /** With no face found, the middle of the frame below this counts as too dark. */
    public static final int NO_FACE_DARK_ON_BELOW = 55;
    /** With no face found, the middle of the frame above this counts as lit. */
    public static final int NO_FACE_DARK_OFF_ABOVE = 70;

    /** The warning state for a face that was found. */
    public static boolean next(boolean dark, int faceLuma) {
        if (faceLuma < 0) {
            return dark;
        }
        if (faceLuma < DARK_ON_BELOW) {
            return true;
        }
        if (faceLuma > DARK_OFF_ABOVE) {
            return false;
        }
        return dark;
    }

    /** The warning state when no face was found, decided on the middle of the frame. */
    public static boolean nextNoFace(boolean dark, int centreLuma) {
        if (centreLuma < NO_FACE_DARK_ON_BELOW) {
            return true;
        }
        if (centreLuma > NO_FACE_DARK_OFF_ABOVE) {
            return false;
        }
        return dark;
    }
}
