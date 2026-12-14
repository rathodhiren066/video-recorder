package com.instinct.videorecorder;

/* loaded from: classes.dex */
public class MainActivity extends android.app.Activity implements android.view.SurfaceHolder.Callback {
    private static final java.lang.String[] AUTO_SETTLE_UI = new java.lang.String[]{"Quick", "After a few seconds"};
    private static final long GUIDE_MIN_GAP = 600;
    private static final long GUIDE_REPEAT_GAP = 12000;
    private static final long QUIET_AFTER_TOUCH = 800;
    private static final int[] REPEAT_SECONDS = {0, 1, 2, 4};
    private static final String[] REPEAT_WORDS = {"Guidance will keep speaking with no gap.", "Guidance will repeat every 1 second.", "Guidance will repeat every 2 seconds.", "Guidance will repeat every 4 seconds."};
    private static final int REQ_PERMS = 10;
    private static final java.lang.String TAG = "VideoRecorder";
    private android.os.Handler bg;
    private android.os.HandlerThread bgThread;
    private android.widget.Button btnAgain;
    private android.widget.Button btnDiagnose;
    private android.widget.Button btnFlip;
    private java.lang.String lastFlipLabel = "";
    private android.widget.Button btnPause;
    private android.widget.Button btnPausePlay;
    private android.widget.Button btnPlay;
    private android.widget.Button btnReport;
    private android.widget.Button btnFullReport;
    private android.widget.Button btnSave;
    private android.widget.Button btnShare;
    private android.widget.Button btnStart;
    private android.widget.Button btnStop;
    private android.widget.Button btnWhere;
    private android.hardware.camera2.CameraDevice cameraDevice;
    private java.lang.String cameraIdStr;
    private android.hardware.camera2.CameraManager cameraManager;
    private boolean cameraOpen;
    private java.io.File currentFile;
    private long recStartedAt;
    private android.os.Vibrator vibrator;
    private boolean vibrateOn = true;
    private long lastBuzzAt;
    private android.widget.CheckBox vibrateBox;
    private int faceCountNow;
    private int faceCountSpoken = -1;
    private long faceCountSpokeAt;
    private boolean pendingCountSay;
    private String pendingCountText = "";
    private byte[] detectBuffer;
    private volatile boolean detectBusy;
    private long framesTotal;
    private com.instinct.videorecorder.HaarFace haar;
    private android.view.SurfaceHolder holder;
    private boolean inResult;
    private long lastDetectAt;
    int busyDrops = 0;
    int gapDrops = 0;
    volatile long queueWaitSum = 0L;
    volatile long taskSum = 0L;
    volatile int taskCount = 0;
    volatile long longestGapMs = 0L;
    final long[] finishTimes = new long[64];
    int finishIdx = 0;
    private long lastFrameMs;
    private long lastGuideAt;
    private java.lang.String lastGuideText;
    private int lastLuma;
    private long lastSayAt;
    private volatile java.lang.String lastVerdictText;
    private byte[] lumaBuf;
    private android.widget.CheckBox mirrorBox;
    private boolean paused;
    private boolean pendingRecordStart;
    private android.widget.VideoView player;
    private android.content.SharedPreferences prefs;
    private java.lang.String prevText;
    private android.view.SurfaceView preview;
    private int previewHeight;
    private int previewRotation;
    private int previewWidth;
    private android.widget.Spinner quality;
    private long quietUntil;
    private android.media.ImageReader reader;
    private android.widget.LinearLayout recordPanel;
    private android.media.MediaRecorder recorder;
    private android.view.Surface recorderSurface;
    private boolean recording;
    private int repeatCount;
    private android.widget.Spinner repeatSpinner;
    private boolean reportInResult;
    private android.widget.LinearLayout resultPanel;
    private android.widget.LinearLayout root;
    private android.net.Uri savedUri;
    private android.hardware.camera2.CameraCaptureSession session;
    private boolean sessionReady;
    private android.widget.LinearLayout settingsPanel;
    // The Settings screen: everything that is a setting lives behind one named button, so the
    // main screen holds only what he uses while shooting.
    private android.widget.LinearLayout settingsScreen;
    private android.widget.Button btnSettings;
    private android.widget.Button btnSettingsBack;
    private android.widget.TextView settingsHeading;
    private boolean resultWasVisible;
    private volatile com.instinct.videorecorder.MainActivity.Snap snap;
    private android.widget.CheckBox soundBox;
    private android.widget.TextView status;
    private boolean surfaceReady;
    private boolean talkBackOn;
    private android.speech.tts.TextToSpeech tts;
    private boolean ttsReady;
    private java.lang.String ttsEngine;
    private java.lang.String ttsVoiceName;
    private java.lang.String ttsLang;
    private float ttsRate;
    private float ttsPitch;
    private boolean toneBusy;
    // ---- photo mode (7.0): a still path that runs beside the preview and the detector
    private final com.instinct.videorecorder.Guide.Centre centreLatch = new com.instinct.videorecorder.Guide.Centre();
    private double curDx;
    private double curDy;
    private double lastShotDx;
    private double lastShotDy;
    private final java.util.ArrayList<java.lang.String> photoFacts = new java.util.ArrayList<>();
    private android.media.SoundPool soundPool;
    private int shutterId = -1;
    private java.lang.String photoNumbers = "";
    private java.lang.String lastTakeFrames = "";
    private volatile long touchQuietUntil;
    private volatile boolean photoQuiet;
    private boolean touchExploration;
    private volatile boolean shotBacklit;
    private java.lang.String lastLightWords = "";
    private volatile float deviceRoll;
    private volatile boolean deviceRollKnown;
    private long tiltBadSince;
    private int tiltState;
    private android.hardware.SensorManager sensorManager;
    private android.widget.Button btnNamePhoto;
    private android.widget.Button btnAnotherPhoto;
    private android.widget.TextView shotResultView;
    private volatile java.lang.String lastShotText = "";
    private android.widget.CheckBox loudBox;
    private long recTotalMs;
    private long recFaceMs;
    private long recOutMs;
    private long recLastTick;
    private long recOutStart;
    private final java.util.ArrayList<long[]> recOutSegments = new java.util.ArrayList<>();
    private boolean loudMode;
    private int savedMusicVolume = -1;
    private double curBoxX;
    private double curBoxY;
    private double curBoxW;
    private double curBoxH;
    private double shotBoxX;
    private double shotBoxY;
    private double shotBoxW;
    private double shotBoxH;
    private int shotFaces;
    private int shotYaw;
    private int shotPitch;
    private int shotRoll;
    private double shotDistCm;
    private volatile long diagnosticUntil;
    private int diagChars;
    private int diagUtterStart;
    private volatile boolean photoMode;
    private volatile boolean autoPhoto = true;
    private android.media.ImageReader photoReader;
    private android.util.Size photoSize;
    private android.hardware.camera2.params.StreamConfigurationMap streamMap;
    private volatile boolean photoBusy;
    private long lastPhotoAt;
    private int photosTaken;
    private int photosFailed;
    private java.lang.String lastPhotoName;
    private java.io.File lastPhotoFile;
    private android.widget.Button btnSavePhoto;
    private android.widget.Button btnDelPhoto;
    private android.widget.Button btnSharePhoto;
    private android.widget.Button btnShareRec;
    private android.widget.Button btnMode;
    private android.widget.Button btnAuto;
    private android.widget.Button btnShot;
    private java.lang.String lastModeLabel;
    private java.lang.String lastAutoLabel;
    private boolean centredNow;
    private int centredEntries;
    private int centredAnnounced;
    private int centredTones;
    private android.media.AudioTrack offTrack;
    // The earphone-only stereo blip. The mono tracks above are untouched: without earphones the
    // app plays exactly what it played before this build.
    private int earphoneTypeCode = -1;
    private volatile int routeChanges;
    private java.lang.String jpegSizeList = "";
    private java.lang.String highResList = "";
    private java.lang.String sizeChoiceWhy = "";
    private android.util.Size highResSize;
    private android.media.ImageReader highResReader;
    private volatile boolean highResPending;
    // The large still is tried in order: biggest 4:3 first, then the next size, then the same
    // sizes again with the preview in the session. One refusal costs one attempt, not the feature.
    private android.util.Size[] highResCandidates;
    private int highResCandidate;
    private boolean highResWithPreview;
    private volatile String highResTried = "";
    private long highResStartedAt;
    private volatile boolean highResBroken;
    private volatile boolean lastShotHighRes;
    private java.lang.String lastPhotoDims = "none";
    private int curBoxLuma = -1;
    private int shotLiveLuma = -1;
    private java.lang.String mapUsed = "plain";
    private int shotTries;
    // The photo flashlight: off, or auto when the light is low. He asked for a real control for it.
    private volatile boolean flashAuto = true;
    private volatile boolean flashAvailable;
    private android.widget.CheckBox flashBox;
    private volatile int flashFires;
    // Light while recording: the torch held on for the whole take on the back camera, and the
    // screen held white on the front camera, which has no LED.
    private volatile boolean videoLight;
    private android.widget.CheckBox videoLightBox;
    private volatile boolean torchHeld;
    private volatile int torchRefusals;
    private android.view.View screenLight;
    private volatile int screenLightUses;
    private float savedBrightness = -1.0f;
    // Every way a shot can be lost, counted by stage, so his report names the stage instead of
    // only a number. A stage that was retried and then worked is not a lost photo.
    private volatile int failCapture, failLargeSave, failOrdSave, failWrite, failLargeSession, failLargeTimeout, failNotReady;
    private volatile int retriesAfterFailure;
    private volatile String lastFailStage = "none";
    private volatile int photoResultWrites;
    private volatile int autoSettleMode;
    private long tightSince;
    private double tightDx;
    private double tightDy;
    private volatile int autoSettleRestarts;
    private volatile boolean autoArmed = true;
    private volatile int autoArmedCount;
    private volatile int autoFired;
    private volatile int autoHeldInBand;
    private volatile int autoRefused;
    private volatile int autoWaitedForCamera;
    private volatile boolean settleArmed;
    private volatile long outOfBandSince;
    private volatile int autoFrameDrops;
    private volatile int stillDetectorFaces;
    private volatile int stillTurnUsed;
    private volatile int analysisW;
    private volatile int analysisH;
    private volatile int frameNo;
    private volatile int framesSinceReconfig;
    private volatile int reconfigCount;
    private volatile long lastReconfigAt;
    private final int[] traceNo = new int[10];
    private final int[] traceCy = new int[10];
    private final int[] traceRot = new int[10];
    private volatile int traceN;
    private volatile int shotFrameNo;
    private volatile int shotCyPct;
    private volatile int shotCxPct;
    private volatile int shotRot;
    private volatile int lastBoxFrameNo;
    private volatile int lastDetsFrameNo;
    private volatile java.lang.String lastDetsReport = "no frame yet";
    private volatile long lastFrameAnalysedAt;
    private final java.lang.String[] traceTag = new java.lang.String[10];
    private volatile int toneStallCount;
    private volatile long toneStallMs;
    private volatile long toneStallLongestMs;
    private volatile int toneWordMismatch;
    private volatile int toneOnFrames;
    private volatile int toneRestartsAfterStall;
    private volatile int speechCutsHeldOff;
    private volatile int speechQueuedBehind;
    private volatile int lightStateSpoken = -1;
    private volatile int lightStateCandidate = -1;
    private volatile long lightCandidateSince;
    private volatile int pendingLightState = -1;
    private volatile long pendingLightAt;
    private volatile long lastLightAnnouncedAt;
    private volatile int lightAnnouncements;
    private volatile int lightAnnouncementsSkipped;
    private volatile int lightChangesSeen;
    private volatile int lightAnnouncementsDropped;
    private volatile int autoFiredInMargin;
    private volatile int speechCutOnNewLine;
    private volatile int telegramShares;
    private volatile int instinctShares;
    private volatile java.lang.String shareTargetsReport = "not asked yet";
    private volatile java.util.List<java.lang.String> shareTargetPkgs = new java.util.ArrayList<java.lang.String>();
    private java.io.File reportFile;
    private volatile int photoResultFaults;
    private volatile boolean captureRetryArmed;
    private volatile boolean retryNormalShot;
    /** Whether the still itself had a face in it, which is not the same as the live count. */
    private volatile boolean shotFaceInStill;
    private boolean offBroken;
    private boolean offCueOn;
    private long offCueBlips;
    /**
     * The centred-ness of the last verdict the tone acted on, and a count of the times a spoken
     * line had to be cut because the tone changed under it. Both exist so the two can never
     * disagree in his ears, and so the next report can prove it.
     */
    private boolean lastSpokenCentred;
    private int speechCutOnFlip;
    // The centre word is spoken with the tone and protected for a moment, so nothing can cut it.
    private volatile long centreWordUntil;
    private volatile int centreWordsSpoken;
    private volatile int centreWordsProtected;
    private int summarySkippedBusy;
    private int summaryInterrupts;
    private java.lang.String heldSpeakKey = "";
    private long heldSpeakAt;
    private int speakHeldAtBoundary;
    private int speechLanguageResult = -999;
    private long offCueSpells;
    private static final long OFF_GAP_MS = 900L;
    private volatile com.instinct.videorecorder.MpFaceMesh mesh;
    private volatile com.instinct.videorecorder.MpSeg seg;
    private boolean meshBroken;
    private volatile boolean segBroken;
    private int meshMs;
    private volatile int segMs;
    private int segFrame;
    private volatile int segRuns;
    private int yawState;
    private int pitchState;
    private int rollState;
    private int distState;
    private String summaryKey = "";
    private String lastSummary = "";
    private long summaryAt;
    private final long[] meshRecent = new long[20];
    private int meshRecentIdx;
    private final long[] analyseTimes = new long[64];
    private final long[] analyseRecent = new long[20];
    private int analyseRecentIdx;
    private int analyseIdx;
    private double focalMm;
    private double sensorWmm;
    private double sensorHmm;
    private volatile com.instinct.videorecorder.MpFaceMesh.Mesh lastMesh;
    private volatile long meshAt;
    private volatile com.instinct.videorecorder.MpSeg.Reading lastSeg;
    private final java.util.concurrent.ExecutorService segPool = java.util.concurrent.Executors.newSingleThreadExecutor();
    volatile boolean segBusy = false;
    volatile int segSkippedBusy = 0;
    volatile long lastDetBlockMs = -1L;
    volatile long lastMeshBlockMs = -1L;
    volatile long lastSegBlockMs = -1L;
    volatile long lastRestMs = -1L;
    volatile long worstDetBlockMs = -1L;
    volatile long worstMeshBlockMs = -1L;
    volatile long worstRestMs = -1L;
    int haarRuns = 0;
    int framesCounted = 0;
    int framesOver100 = 0;
    int framesOver200 = 0;
    int framesOver400 = 0;
    private double lastOffsetX;
    private double lastOffsetY;
    private double lastOffsetPxX;
    private double lastOffsetPxY;
    private int facing = 1;
    private int cameraId = -1;
    private int sensorOrientation = 90;
    private int lastRotUsed = -1;
    private volatile int lastBoxes = 0;
    private double lastBestW = 0.0d;
    private double lastBestCx = 0.0d;
    private double lastBestCy = 0.0d;
    private boolean modelReady = false;
    private long lastSweepAt = 0;
    private int frameSeq = 0;
    private long lastDetAt = 0L;
    private int detRuns = 0;
    private int detSkips = 0;
    private final com.instinct.videorecorder.DistanceCheck distanceCheck = new com.instinct.videorecorder.DistanceCheck();
    private final com.instinct.videorecorder.PoseCheck poseCheck = new com.instinct.videorecorder.PoseCheck();
    private volatile boolean poseUsingMatrix = false;
    private volatile int matrixPoseSeen = 0;
    private volatile int lastBoxLuma = -1;
    private volatile int lastCentreLuma = -1;
    private volatile double matrixYawDeg = 0.0d;
    private volatile double matrixPitchDeg = 0.0d;
    private volatile double matrixRollDeg = 0.0d;
    private volatile double matrixDistanceCm = 0.0d;
    private volatile double landmarkYawDeg = 0.0d;
    private volatile double landmarkRollDeg = 0.0d;
    private volatile double landmarkDistanceCm = 0.0d;
    private int searchMode = 0;
    private long lastFullSweepAt = 0;
    private boolean rotLocked = false;
    private boolean darkState = false;
    private int lastFacePxW = 0;
    private long lastFaceAt = 0;
    private double lastBoxX = 0.0d;
    private double lastBoxY = 0.0d;
    private double lastBoxW = 0.0d;
    private double lastBoxH = 0.0d;
    private int lastBoxPxW = 0;
    private int lastBoxPxH = 0;
    private long lastBoxAt = 0;
    private volatile long lastMinGapMs = 120;
    private long allocDetSum;
    private long allocMeshSum;
    private long allocSegSum;
    private long allocRestSum;
    private int allocFrames;
    private long prevFrameArrivalMs;
    private long worstGapCameraMs = -1;
    private byte[] frameBufA;
    private byte[] frameBufB;
    private boolean frameBufFlip;
    private long lastRotLockAt = 0;
    private boolean frameStallWarned = false;
    private long lastFrameRecoveryAt = 0;
    private final java.util.concurrent.ExecutorService detectPool = java.util.concurrent.Executors.newSingleThreadExecutor();
    private volatile java.lang.String lastVerdictKey = "";
    private final long[] frameTimes = new long[64];
    private int frameTimeIdx = 0;
    private long cascadeParseMs = -1;
    private long lastAnalyseMs = -1;
    private volatile com.instinct.videorecorder.MpFace mp;
    private volatile com.instinct.videorecorder.MpFaceMlKit mlkit;
    private boolean mpBroken;
    private final com.instinct.videorecorder.Tracker tracker = new com.instinct.videorecorder.Tracker();
    private volatile long lastVerdictAt;
    private long lastSpeakAt;
    private int lastSpeakChars;
    private int utterSeq;
    private int utterStarted;
    private java.lang.String spokenKey = "";
    private java.lang.String pendingKey = "";
    private long pendingSince;
    private java.lang.String detectorUsed = "none";
    private volatile int mlKitFrames = 0;
    private volatile int mpFrames = 0;
    private volatile int haarFrames = 0;
    private final java.util.ArrayList<java.lang.Long> guideChangeTimes = new java.util.ArrayList<java.lang.Long>();
    private double lastMovePx;
    private final double[] moveWin = new double[120];
    private final long[] moveAt = new long[120];
    private int movePos;
    private int centredDips;
    private final java.util.ArrayList<java.lang.String> eventLog = new java.util.ArrayList<>();
    private int qualitySel = 0;
    private int repeatIndex = 0;
    private final android.os.Handler ui = new android.os.Handler(android.os.Looper.getMainLooper());
    private final java.lang.Runnable summaryTick = new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.19
        @Override // java.lang.Runnable
        public void run() {
            try {
                long tickNow = android.os.SystemClock.uptimeMillis();
                if (com.instinct.videorecorder.MainActivity.this.highResPending && tickNow - com.instinct.videorecorder.MainActivity.this.highResStartedAt > 6000L) {
                    com.instinct.videorecorder.MainActivity.this.highResFailed("no picture in six seconds");
                }
                com.instinct.videorecorder.MainActivity.this.checkTilt(tickNow);
                com.instinct.videorecorder.MainActivity.this.maybeSummarise();
            } catch (java.lang.Throwable th) {
            }
            com.instinct.videorecorder.MainActivity.this.ui.postDelayed(this, 500L);
        }
    };
    private final java.lang.Runnable repeatTick = new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.20
        @Override // java.lang.Runnable
        public void run() {
            long uptimeMillis = android.os.SystemClock.uptimeMillis();
            if (!com.instinct.videorecorder.MainActivity.this.recording) {
                com.instinct.videorecorder.MainActivity.this.frameStallWarned = false;
            }
            com.instinct.videorecorder.MainActivity.this.updateElapsedText(uptimeMillis);
            boolean z = com.instinct.videorecorder.MainActivity.this.lastFrameMs == 0 || uptimeMillis - com.instinct.videorecorder.MainActivity.this.lastFrameMs > 3000;
            if (z && com.instinct.videorecorder.MainActivity.this.recording && !com.instinct.videorecorder.MainActivity.this.frameStallWarned && uptimeMillis - com.instinct.videorecorder.MainActivity.this.lastSayAt > 4000) {
                com.instinct.videorecorder.MainActivity.this.frameStallWarned = true;
                com.instinct.videorecorder.MainActivity.this.logEvent("picture frames stalled during recording");
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Recording. The camera has stopped sending pictures, so guidance is paused."));
            }
            if (!z && com.instinct.videorecorder.MainActivity.this.cameraOpen && !com.instinct.videorecorder.MainActivity.this.inResult && com.instinct.videorecorder.MainActivity.this.lastVerdictText != null && uptimeMillis - com.instinct.videorecorder.MainActivity.this.lastSpeakAt >= com.instinct.videorecorder.MainActivity.this.watchdogMs()) {
                com.instinct.videorecorder.MainActivity.access$3208(com.instinct.videorecorder.MainActivity.this);
                com.instinct.videorecorder.MainActivity.this.maybeRepeat();
            }
            if (com.instinct.videorecorder.MainActivity.this.pendingLightState >= 0) {
                long waited = uptimeMillis - com.instinct.videorecorder.MainActivity.this.pendingLightAt;
                // The centring line speaks almost constantly, so waiting for a silent moment starved
                // this completely: fourteen changes, nothing said. It takes the first gap it finds,
                // and if a line is still going after 1.2 seconds it takes the voice anyway, the way
                // the centre word does. It is one short sentence and it is rate limited, so it
                // cannot loop or talk over him every few seconds.
                if (com.instinct.videorecorder.MainActivity.this.photoQuiet) {
                    com.instinct.videorecorder.MainActivity.this.pendingLightState = -1;
                    com.instinct.videorecorder.MainActivity.this.lightAnnouncementsDropped++;
                } else if (!com.instinct.videorecorder.MainActivity.this.speechBusy(uptimeMillis) || waited >= 1200L) {
                    int lightToSay = com.instinct.videorecorder.MainActivity.this.pendingLightState;
                    com.instinct.videorecorder.MainActivity.this.pendingLightState = -1;
                    int lightFresh = com.instinct.videorecorder.MainActivity.this.darkState ? 1 : ((com.instinct.videorecorder.MainActivity.this.lastSeg != null && com.instinct.videorecorder.MainActivity.this.lastSeg.ok && com.instinct.videorecorder.MainActivity.this.lastSeg.backlit) ? 2 : 0);
                    if (lightFresh != lightToSay) {
                        // The light moved again while this waited. Saying the old news would be a
                        // claim about a state he is no longer in, so it is dropped, not spoken.
                        com.instinct.videorecorder.MainActivity.this.lightAnnouncementsDropped++;
                        com.instinct.videorecorder.MainActivity.this.lightStateSpoken = lightFresh;
                    } else {
                        com.instinct.videorecorder.MainActivity.this.lightAnnouncements++;
                        com.instinct.videorecorder.MainActivity.this.lastLightAnnouncedAt = uptimeMillis;
                        com.instinct.videorecorder.MainActivity.this.lightStateSpoken = lightToSay;
                        if (lightToSay == 0) {
                            com.instinct.videorecorder.MainActivity.this.speak(com.instinct.videorecorder.Lang.tr("The light is on your face now."), true);
                        } else if (lightToSay == 1) {
                            com.instinct.videorecorder.MainActivity.this.speak(com.instinct.videorecorder.Lang.tr("It is too dark to see your face. Move to a brighter place, or turn on a light."), true);
                        } else {
                            com.instinct.videorecorder.MainActivity.this.speak(com.instinct.videorecorder.Lang.tr("The light is behind you. Turn around so the light is in front of you."), true);
                        }
                    }
                }
            }
            if (com.instinct.videorecorder.MainActivity.this.beepOn && com.instinct.videorecorder.MainActivity.this.lastFrameAnalysedAt > 0L && uptimeMillis - com.instinct.videorecorder.MainActivity.this.lastFrameAnalysedAt > 700L) {
                long quietFor = uptimeMillis - com.instinct.videorecorder.MainActivity.this.lastFrameAnalysedAt;
                com.instinct.videorecorder.MainActivity.this.toneStallCount = com.instinct.videorecorder.MainActivity.this.toneStallCount + 1;
                com.instinct.videorecorder.MainActivity.this.toneStallMs = com.instinct.videorecorder.MainActivity.this.toneStallMs + quietFor;
                if (quietFor > com.instinct.videorecorder.MainActivity.this.toneStallLongestMs) {
                    com.instinct.videorecorder.MainActivity.this.toneStallLongestMs = quietFor;
                }
                com.instinct.videorecorder.MainActivity.this.logEvent("the centre tone was still sounding with no new camera frame for " + quietFor + " ms, so it is stopped until a fresh frame says centred again");
                com.instinct.videorecorder.MainActivity.this.stopBeep();
                com.instinct.videorecorder.MainActivity.this.cueGate.reset();
            }
            com.instinct.videorecorder.MainActivity.this.ui.postDelayed(this, 250L);
        }
    };
    private final android.hardware.camera2.CameraDevice.StateCallback deviceCallback = new android.hardware.camera2.CameraDevice.StateCallback() { // from class: com.instinct.videorecorder.MainActivity.21
        @Override // android.hardware.camera2.CameraDevice.StateCallback
        public void onOpened(android.hardware.camera2.CameraDevice cameraDevice) {
            com.instinct.videorecorder.MainActivity.this.cameraDevice = cameraDevice;
            com.instinct.videorecorder.MainActivity.this.cameraOpen = true;
            com.instinct.videorecorder.MainActivity.this.logEvent("camera " + com.instinct.videorecorder.MainActivity.this.cameraIdStr + " opened, detector pictures " + com.instinct.videorecorder.MainActivity.this.previewWidth + "x" + com.instinct.videorecorder.MainActivity.this.previewHeight);
            com.instinct.videorecorder.MainActivity.this.createSession(false);
            final android.media.CamcorderProfile pickProfile = com.instinct.videorecorder.MainActivity.this.pickProfile();
            com.instinct.videorecorder.MainActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.21.1
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.applyPreviewMirror();
                    com.instinct.videorecorder.MainActivity.this.updateUi();
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Camera ready. ") + com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.facing == 1 ? "Front camera. " : "Back camera. ") + com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.qualityName(com.instinct.videorecorder.MainActivity.this.qualitySel)) + ", " + pickProfile.videoFrameWidth + " by " + pickProfile.videoFrameHeight + ".");
                }
            });
        }

        @Override // android.hardware.camera2.CameraDevice.StateCallback
        public void onDisconnected(android.hardware.camera2.CameraDevice cameraDevice) {
            cameraDevice.close();
            com.instinct.videorecorder.MainActivity.this.cameraDevice = null;
            com.instinct.videorecorder.MainActivity.this.cameraOpen = false;
            com.instinct.videorecorder.MainActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.21.2
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("The camera was taken by another app. Double tap Switch camera to start it again."));
                }
            });
        }

        @Override // android.hardware.camera2.CameraDevice.StateCallback
        public void onError(android.hardware.camera2.CameraDevice cameraDevice, int i) {
            android.util.Log.w(com.instinct.videorecorder.MainActivity.TAG, "camera error " + i);
            com.instinct.videorecorder.MainActivity.this.logEvent("camera error " + i);
            cameraDevice.close();
            com.instinct.videorecorder.MainActivity.this.cameraDevice = null;
            com.instinct.videorecorder.MainActivity.this.cameraOpen = false;
            com.instinct.videorecorder.MainActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.21.3
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("The camera could not start. Double tap Switch camera to try again."));
                }
            });
        }
    };
    private int sessionAttempt = 0;
    private final android.media.ImageReader.OnImageAvailableListener imageListener = new android.media.ImageReader.OnImageAvailableListener() { // from class: com.instinct.videorecorder.MainActivity.23
        @Override // android.media.ImageReader.OnImageAvailableListener
        public void onImageAvailable(android.media.ImageReader imageReader) {
            android.media.Image image = null;
            try {
                image = imageReader.acquireLatestImage();
                if (image == null) {
                    return;
                }
                int width = image.getWidth();
                int height = image.getHeight();
                android.media.Image.Plane plane = image.getPlanes()[0];
                java.nio.ByteBuffer buffer = plane.getBuffer();
                int rowStride = plane.getRowStride();
                int pixelStride = plane.getPixelStride();
                if (com.instinct.videorecorder.MainActivity.this.lumaBuf == null || com.instinct.videorecorder.MainActivity.this.lumaBuf.length != width * height) {
                    com.instinct.videorecorder.MainActivity.this.lumaBuf = new byte[width * height];
                }
                byte[] bArr = com.instinct.videorecorder.MainActivity.this.lumaBuf;
                buffer.rewind();
                if (pixelStride == 1 && rowStride == width) {
                    buffer.get(bArr, 0, width * height);
                } else {
                    for (int i = 0; i < height; i++) {
                        int i2 = i * rowStride;
                        for (int i3 = 0; i3 < width; i3++) {
                            int i4 = (i3 * pixelStride) + i2;
                            bArr[(i * width) + i3] = i4 < buffer.limit() ? buffer.get(i4) : (byte) 0;
                        }
                    }
                }
                com.instinct.videorecorder.MainActivity.this.handleFrame(bArr, width, height);
            } catch (java.lang.Throwable th) {
                android.util.Log.w(com.instinct.videorecorder.MainActivity.TAG, "picture frame failed", th);
            } finally {
                if (image != null) {
                    image.close();
                }
            }
        }
    };

    static /* synthetic */ int access$3208(com.instinct.videorecorder.MainActivity mainActivity) {
        int i = mainActivity.repeatCount;
        mainActivity.repeatCount = i + 1;
        return i;
    }

    static /* synthetic */ int access$4808(com.instinct.videorecorder.MainActivity mainActivity) {
        int i = mainActivity.sessionAttempt;
        mainActivity.sessionAttempt = i + 1;
        return i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public static final class Snap {
        final int boxes;
        final double cx;
        final double cy;
        final java.lang.String key;
        final int luma;
        final int rot;
        final int searchMode;
        final java.lang.String text;
        final double w;

        Snap(int i, java.lang.String str, java.lang.String str2, double d, double d2, double d3, int i2, int i3, int i4) {
            this.boxes = i;
            this.key = str;
            this.text = str2;
            this.w = d;
            this.cx = d2;
            this.cy = d3;
            this.luma = i2;
            this.rot = i3;
            this.searchMode = i4;
        }
    }

    @Override // android.app.Activity
    protected void onCreate(android.os.Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        android.view.accessibility.AccessibilityManager accessibilityManager = (android.view.accessibility.AccessibilityManager) getSystemService("accessibility");
        this.talkBackOn = accessibilityManager != null && accessibilityManager.isTouchExplorationEnabled();
        final android.speech.tts.TextToSpeech.OnInitListener onInitListener = new android.speech.tts.TextToSpeech.OnInitListener() { // from class: com.instinct.videorecorder.MainActivity.1
            @Override // android.speech.tts.TextToSpeech.OnInitListener
            public void onInit(int i) {
                if (i == 0) {
                    com.instinct.videorecorder.MainActivity.this.setupVoice();
                    return;
                }
                com.instinct.videorecorder.MainActivity.this.ttsInitError = i;
                android.util.Log.w(com.instinct.videorecorder.MainActivity.TAG, "speech engine did not start: " + i);
                // One retry on the system default engine. The named engine comes from the
                // phone's own setting and may be a third-party app that cannot be bound from
                // here, which is what error -1 looks like. Falling straight to TalkBack would
                // put every spoken line into a queue we cannot see, so try the default first.
                if (!com.instinct.videorecorder.MainActivity.this.ttsRetried) {
                    com.instinct.videorecorder.MainActivity.this.ttsRetried = true;
                    try {
                        if (com.instinct.videorecorder.MainActivity.this.tts != null) {
                            com.instinct.videorecorder.MainActivity.this.tts.shutdown();
                        }
                    } catch (java.lang.Throwable thShut) {
                    }
                    try {
                        com.instinct.videorecorder.MainActivity.this.tts = new android.speech.tts.TextToSpeech(com.instinct.videorecorder.MainActivity.this, this);
                        com.instinct.videorecorder.MainActivity.this.logEvent("named speech engine " + engineNameForReport + " refused with " + i + ", trying the system default engine");
                    } catch (java.lang.Throwable thRetry) {
                        com.instinct.videorecorder.MainActivity.this.logEvent("the system default speech engine could not be started either: " + thRetry);
                    }
                }
            }
        };
        java.lang.String engine = systemVoiceEngine();
        this.engineNameForReport = engine == null ? "the system default" : engine;
        if (engine != null) {
            this.tts = new android.speech.tts.TextToSpeech(this, onInitListener, engine);
        } else {
            this.tts = new android.speech.tts.TextToSpeech(this, onInitListener);
        }
        try {
            android.media.AudioManager audioManager = (android.media.AudioManager) getSystemService("audio");
            if (audioManager != null) {
                this.audioDeviceCallback = new android.media.AudioDeviceCallback() {
                    @Override // android.media.AudioDeviceCallback
                    public void onAudioDevicesAdded(android.media.AudioDeviceInfo[] added) {
                        com.instinct.videorecorder.MainActivity.this.onOutputDeviceChanged();
                    }

                    @Override // android.media.AudioDeviceCallback
                    public void onAudioDevicesRemoved(android.media.AudioDeviceInfo[] removed) {
                        com.instinct.videorecorder.MainActivity.this.onOutputDeviceChanged();
                    }
                };
                audioManager.registerAudioDeviceCallback(this.audioDeviceCallback, null);
                this.logEvent("watching for earphones being plugged in or pulled out");
            }
        } catch (java.lang.Throwable thAudio) {
            this.logEvent("could not watch for earphones: " + thAudio);
        }
        android.content.SharedPreferences sharedPreferences = getSharedPreferences("vr", 0);
        this.prefs = sharedPreferences;
        this.vibrateOn = sharedPreferences.getBoolean("vibrate", true);
        int langPref = sharedPreferences.getInt("lang", 0);
        com.instinct.videorecorder.Lang.current = (langPref == com.instinct.videorecorder.Lang.HI || langPref == com.instinct.videorecorder.Lang.GU) ? langPref : com.instinct.videorecorder.Lang.EN;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 31) {
                android.os.VibratorManager vibratorManager = (android.os.VibratorManager) getSystemService("vibrator_manager");
                this.vibrator = vibratorManager == null ? null : vibratorManager.getDefaultVibrator();
            } else {
                this.vibrator = (android.os.Vibrator) getSystemService("vibrator");
            }
        } catch (java.lang.Throwable th) {
            this.vibrator = null;
        }
        int i = sharedPreferences.getInt("repeat_index", 0);
        this.repeatIndex = i;
        if (i < 0 || i >= REPEAT_SECONDS.length) {
            this.repeatIndex = 0;
        }
        if (!sharedPreferences.getBoolean("guidance_v2", false)) {
            this.repeatIndex = 0;
            sharedPreferences.edit().putInt("repeat_index", 0).putBoolean("guidance_v2", true).apply();
        }
        buildUi();
        this.ui.postDelayed(this.repeatTick, 1200L);
        this.ui.postDelayed(this.summaryTick, 3000L);
        new java.lang.Thread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    com.instinct.videorecorder.HaarFace.NORM_MODE = 1;
                    com.instinct.videorecorder.HaarFace.MIN_COUNT = 3;
                    long uptimeMillis = android.os.SystemClock.uptimeMillis();
                    final com.instinct.videorecorder.HaarFace loadFromAssets = com.instinct.videorecorder.HaarFace.loadFromAssets(com.instinct.videorecorder.MainActivity.this.getAssets(), "haarcascade_frontalface_default.xml");
                    com.instinct.videorecorder.MainActivity.this.cascadeParseMs = android.os.SystemClock.uptimeMillis() - uptimeMillis;
                    com.instinct.videorecorder.MainActivity.this.logEvent("backup face cascade loaded in " + com.instinct.videorecorder.MainActivity.this.cascadeParseMs + " ms at startup");
                    com.instinct.videorecorder.MainActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            com.instinct.videorecorder.MainActivity.this.haar = loadFromAssets;
                            com.instinct.videorecorder.MainActivity.this.modelReady = true;
                        }
                    });
                } catch (java.lang.Throwable th) {
                    android.util.Log.w(com.instinct.videorecorder.MainActivity.TAG, "face model failed to load", th);
                }
            }
        }).start();
        new java.lang.Thread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.99
            @Override // java.lang.Runnable
            public void run() {
                com.instinct.videorecorder.MpFace created = com.instinct.videorecorder.MpFace.create(com.instinct.videorecorder.MainActivity.this.getApplicationContext());
                com.instinct.videorecorder.MainActivity.this.mp = created;
                com.instinct.videorecorder.MainActivity.this.logEvent("advanced detector " + created.status + (created.loadMs >= 0 ? " in " + created.loadMs + " ms" : ""));
                com.instinct.videorecorder.MpFaceMlKit mlkitCreated = com.instinct.videorecorder.MpFaceMlKit.create(com.instinct.videorecorder.MainActivity.this.getApplicationContext());
                com.instinct.videorecorder.MainActivity.this.mlkit = mlkitCreated;
                com.instinct.videorecorder.MainActivity.this.logEvent("ML Kit face detector " + mlkitCreated.status + (mlkitCreated.loadMs >= 0 ? " in " + mlkitCreated.loadMs + " ms" : ""));
            }
        }).start();
        new java.lang.Thread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.94
            @Override // java.lang.Runnable
            public void run() {
                com.instinct.videorecorder.MpFaceMesh meshModel = com.instinct.videorecorder.MpFaceMesh.create(com.instinct.videorecorder.MainActivity.this.getApplicationContext());
                com.instinct.videorecorder.MainActivity.this.mesh = meshModel;
                com.instinct.videorecorder.MainActivity.this.logEvent("face landmarker " + meshModel.status + (meshModel.loadMs >= 0 ? " in " + meshModel.loadMs + " ms" : ""));
                com.instinct.videorecorder.MpSeg segModel = com.instinct.videorecorder.MpSeg.create(com.instinct.videorecorder.MainActivity.this.getApplicationContext());
                com.instinct.videorecorder.MainActivity.this.seg = segModel;
                com.instinct.videorecorder.MainActivity.this.logEvent("selfie segmenter " + segModel.status + (segModel.loadMs >= 0 ? " in " + segModel.loadMs + " ms" : ""));
            }
        }).start();
        if (!hasPermissions()) {
            requestPermissions(new java.lang.String[]{"android.permission.CAMERA", "android.permission.RECORD_AUDIO"}, REQ_PERMS);
        }
    }

    private java.lang.String systemVoiceEngine() {
        try {
            java.lang.String str = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.TTS_DEFAULT_SYNTH);
            if (str != null && str.length() > 0) {
                return str;
            }
        } catch (java.lang.Throwable th) {
        }
        return null;
    }

    private float systemFloat(java.lang.String str, float f) {
        try {
            java.lang.String str2 = android.provider.Settings.Secure.getString(getContentResolver(), str);
            if (str2 != null && str2.length() > 0) {
                float parseFloat = java.lang.Float.parseFloat(str2);
                if (parseFloat > 0.0f) {
                    return parseFloat;
                }
            }
        } catch (java.lang.Throwable th) {
        }
        return f;
    }

    private void setupVoice() {
        try {
            this.ttsEngine = this.tts.getDefaultEngine();
        } catch (java.lang.Throwable th) {
        }
        try {
            android.speech.tts.Voice voice = this.tts.getVoice();
            if (voice != null) {
                this.ttsVoiceName = voice.getName();
                this.ttsLang = voice.getLocale() == null ? "unknown" : voice.getLocale().toString();
            }
        } catch (java.lang.Throwable th2) {
        }
        this.ttsRate = systemFloat(android.provider.Settings.Secure.TTS_DEFAULT_RATE, 100.0f) / 100.0f;
        this.ttsPitch = systemFloat(android.provider.Settings.Secure.TTS_DEFAULT_PITCH, 100.0f) / 100.0f;
        try {
            this.tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                @Override // android.speech.tts.UtteranceProgressListener
                public void onStart(java.lang.String str) {
                    com.instinct.videorecorder.MainActivity.this.onUtteranceStart(str);
                }

                @Override // android.speech.tts.UtteranceProgressListener
                public void onDone(java.lang.String str) {
                    com.instinct.videorecorder.MainActivity.this.onUtteranceEnd(str);
                }

                @Override // android.speech.tts.UtteranceProgressListener
                public void onStop(java.lang.String str, boolean z) {
                    com.instinct.videorecorder.MainActivity.this.onUtteranceEnd(str);
                }

                @Override // android.speech.tts.UtteranceProgressListener
                public void onError(java.lang.String str) {
                    com.instinct.videorecorder.MainActivity.this.onUtteranceEnd(str);
                }
            });
        } catch (java.lang.Throwable th3) {
        }
        this.ttsReady = true;
        try {
            this.tts.setAudioAttributes(speechAttributes());
            this.logEvent("speech set to the media stream so it follows the headset");
        } catch (java.lang.Throwable thAttr) {
            this.logEvent("speech audio attributes refused: " + thAttr);
        }
        this.logEvent("speech engine " + this.ttsEngine + ", voice " + this.ttsVoiceName + ", language " + this.ttsLang);
        applySpeechLanguage();
    }

    /**
     * Points the speech engine at the language the app is speaking, but only when the engine has
     * a voice for it.
     *
     * His report shows the engine's own voice set to English while the app hands it Hindi or
     * Gujarati text, so the words were read by a voice that was never meant to say them. That
     * does not change the meaning, but it changes how long a line takes and how well it carries,
     * and the length is what lets a spoken line outlive the state it describes. If the engine has
     * no voice for the chosen language the setting is left alone rather than risking silence,
     * and the report says which of the two happened.
     */
    private void applySpeechLanguage() {
        try {
            if (this.tts == null || !this.ttsReady || com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.EN) {
                this.speechLanguageResult = android.speech.tts.TextToSpeech.LANG_AVAILABLE;
                return;
            }
            java.util.Locale want = com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.HI ? new java.util.Locale("hi", "IN") : new java.util.Locale("gu", "IN");
            int result = this.tts.setLanguage(want);
            this.speechLanguageResult = result;
            if (result == android.speech.tts.TextToSpeech.LANG_MISSING_DATA || result == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED) {
                this.tts.setLanguage(java.util.Locale.ENGLISH);
                this.logEvent("the speech engine has no voice for " + want + ", so the text is read by its English voice");
            } else {
                this.logEvent("speech language set to " + want + ", result " + result);
            }
        } catch (java.lang.Throwable th) {
            this.logEvent("could not set the speech language: " + th);
        }
    }

    private java.lang.String voiceLine() {
        java.lang.String systemVoiceEngine = systemVoiceEngine();
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        if (this.ttsReady) {
            sb.append("app speech ready");
            sb.append(", engine ").append(this.ttsEngine == null ? "unknown" : this.ttsEngine);
            sb.append(", voice ").append(this.ttsVoiceName == null ? "engine default" : this.ttsVoiceName);
            sb.append(", language ").append(this.ttsLang == null ? "engine default" : this.ttsLang);
            sb.append(", rate ").append(this.ttsRate).append(", pitch ").append(this.ttsPitch);
        } else {
            sb.append("app speech engine not started, guidance spoken by TalkBack, start error ").append(this.ttsInitError);
            sb.append(", named engine ").append(this.engineNameForReport).append(this.ttsRetried ? ", retried on the system default and that failed too" : ", no retry made");
            sb.append(", system engine ").append(systemVoiceEngine == null ? "unset" : systemVoiceEngine);
        }
        sb.append(", TalkBack ").append(this.talkBackOn ? "on" : "off");
        sb.append(", lines handed to speech ").append(this.utterSeq);
        sb.append(", speech cut when the tone changed state ").append(this.speechCutOnFlip).append(" times, summaries skipped rather than queued ").append(this.summarySkippedBusy).append(" times");
        sb.append(", voice for the chosen language: ").append(this.speechLanguageResult == android.speech.tts.TextToSpeech.LANG_MISSING_DATA ? "missing on this engine" : this.speechLanguageResult == android.speech.tts.TextToSpeech.LANG_NOT_SUPPORTED ? "not supported by this engine" : this.speechLanguageResult == -999 ? "not asked yet" : "available");
        if (this.ttsReady) {
            sb.append(", started ").append(this.utterStarted);
        }
        return sb.toString();
    }

    /**
     * One short tap when the face comes to the centre, and nothing else at all.
     *
     * His words: vibrate when the face comes to the centre, do not buzz again and again. So the
     * correction buzz is gone, and a brief wobble across the edge of the centre zone does not
     * tap again: a tap needs the face to have been away from the centre for a while, which is
     * what a real re-entry looks like.
     */
    private void buzzCentred() {
        if (!this.vibrateOn || this.vibrator == null || !this.vibrator.hasVibrator()) {
            return;
        }
        long now = android.os.SystemClock.uptimeMillis();
        if (now - this.lastBuzzAt < 400L) {
            return;
        }
        if (this.lastCentredAt != 0L && now - this.lastCentredAt < 1500L) {
            return;
        }
        this.lastBuzzAt = now;
        try {
            if (android.os.Build.VERSION.SDK_INT >= 26) {
                this.vibrator.vibrate(android.os.VibrationEffect.createOneShot(70L, 140));
            } else {
                this.vibrator.vibrate(70L);
            }
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "vibration failed", th);
        }
    }

    /**
     * The cue when the face comes to the centre.
     *
     * Two different sounds for two different jobs. Before recording it is a long steady tone
     * that lasts exactly as long as the face stays centred, so he can frame himself by ear and
     * it re-arms every time the face comes back. During a take it is the short two note chime,
     * because a continuous tone would be recorded by the microphone.
     */
    private void centreCue() {
        this.centredTones++;
        this.buzzCentred();
        if (!this.recording || this.headphonesOn()) {
            startBeep();
        } else {
            playShortChime();
        }
        // The word goes out with the tone, in the same breath. Before this it was only ever
        // said inside the guidance line, and the state change stopped that line before he
        // heard it, which is the bug he called out. Now the word is its own utterance and it
        // is protected for a moment, so no state change and no summary can cut it.
        this.centreWordUntil = android.os.SystemClock.uptimeMillis() + 1600L;
        this.centreWordsSpoken++;
        speak(com.instinct.videorecorder.Lang.tr("Centred."), true);
    }

    /**
     * True when the sound is going to headphones or a wired headset, so a tone cannot reach the
     * microphone that is recording him. Bluetooth is left out on purpose: a Bluetooth speaker
     * would put the tone straight back into the room.
     */
    /**
     * True when sound is going to earphones rather than into the room.
     *
     * He asked for earphones of any kind to count: wired headphones, a wired headset, USB, and
     * Bluetooth. A Bluetooth speaker is deliberately not counted, because a speaker plays the
     * tone back into the room and the microphone would record it, which is the whole reason this
     * test exists. The list is read from the live audio outputs on every call rather than cached,
     * so plugging in or pulling out takes effect immediately.
     */
    private boolean headphonesOn() {
        try {
            android.media.AudioManager audioManager = (android.media.AudioManager) getSystemService("audio");
            if (audioManager == null) {
                return false;
            }
            for (android.media.AudioDeviceInfo device : audioManager.getDevices(android.media.AudioManager.GET_DEVICES_OUTPUTS)) {
                int type = device.getType();
                if (type == android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES
                        || type == android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET
                        || type == android.media.AudioDeviceInfo.TYPE_USB_HEADSET
                        || type == android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
                        || type == android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                        || type == android.media.AudioDeviceInfo.TYPE_BLE_HEADSET) {
                    this.headphonesSeen = true;
                    this.earphoneType = earphoneName(type);
                    this.earphoneTypeCode = type;
                    return true;
                }
            }
            this.earphoneType = "none";
        } catch (java.lang.Throwable th) {
        }
        return false;
    }

    private static java.lang.String earphoneName(int type) {
        if (type == android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES) {
            return "wired headphones";
        }
        if (type == android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET) {
            return "wired headset";
        }
        if (type == android.media.AudioDeviceInfo.TYPE_USB_HEADSET) {
            return "USB headset";
        }
        if (type == android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP) {
            return "Bluetooth A2DP";
        }
        if (type == android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO) {
            return "Bluetooth SCO";
        }
        if (type == android.media.AudioDeviceInfo.TYPE_BLE_HEADSET) {
            return "Bluetooth LE headset";
        }
        return "unknown";
    }

    /**
     * Reacts the moment an output device appears or disappears.
     *
     * Only a take is affected: the preview keeps exactly the behaviour it has now. Plugging
     * earphones in during a take starts the steady tone straight away if he is already centred,
     * and pulling them out silences both tones on the spot, before the next frame is analysed,
     * so nothing can leak into the recording.
     */
    private void onOutputDeviceChanged() {
        this.routeChanges++;
        // Every sound is media usage, so the system moves them all when a headset comes or
        // goes. The speech engine is re-pointed here as well, because it caches its route.
        try {
            if (this.tts != null && this.ttsReady) {
                this.tts.setAudioAttributes(speechAttributes());
            }
        } catch (java.lang.Throwable thRoute) {
        }
        this.logEvent("audio output changed: " + (headphonesOn() ? earphoneType : "phone speaker") + ", all sounds follow it");
        if (!this.recording) {
            return;
        }
        if (this.headphonesOn()) {
            if (this.centredNow) {
                startBeep();
            }
        } else {
            stopBeep();
            stopOffCue();
        }
    }

    /**
     * The audio attributes every sound effect in this app uses.
     *
     * USAGE_MEDIA is the usage Android moves to a Bluetooth headset when one connects. The
     * shutter used to be built with usage 4, which is USAGE_ALARM, and Android keeps alarms on
     * the phone's own speaker on purpose, so the shutter stayed behind while everything else
     * moved. This is the fix: one usage for every sound.
     */
    private static android.media.AudioAttributes soundAttributes() {
        return new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
    }

    /** Speech is media usage too, so the guidance follows the headset with everything else. */
    private static android.media.AudioAttributes speechAttributes() {
        return new android.media.AudioAttributes.Builder()
                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SPEECH)
                .build();
    }

    /** The short two note chime, played through one track that is reused every time. */
    private void playShortChime() {
        if (this.chimeBroken) {
            return;
        }
        try {
            if (this.chimeTrack == null) {
                int sampleRate = 44100;
                short[] data = com.instinct.videorecorder.Chime.centred(sampleRate);
                this.chimeTrack = new android.media.AudioTrack.Builder()
                        .setAudioAttributes(new android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                        .setAudioFormat(new android.media.AudioFormat.Builder()
                                .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build())
                        .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(data.length * 2)
                        .build();
                this.chimeTrack.write(data, 0, data.length);
            }
            this.chimeTrack.stop();
            this.chimeTrack.reloadStaticData();
            this.chimeTrack.play();
            final android.media.AudioTrack track = this.chimeTrack;
            this.ui.postDelayed(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.98
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        track.pause();
                    } catch (java.lang.Throwable th) {
                    }
                }
            }, 400L);
        } catch (java.lang.Throwable th) {
            this.chimeBroken = true;
            android.util.Log.w(TAG, "centred chime failed", th);
        }
    }

    /** The long framing tone: one hundred milliseconds of a steady note, looped without a seam. */
    private void startBeep() {
        if (this.beepBroken || this.beepOn || this.appPaused || this.finished) {
            return;
        }
        if (this.recording && !this.headphonesOn()) {
            return;
        }
        try {
            if (this.beepTrack == null) {
                int sampleRate = 44100;
                int frames = sampleRate / 10;
                short[] data = new short[frames];
                for (int i = 0; i < frames; i++) {
                    double value = java.lang.Math.sin(2.0d * java.lang.Math.PI * 660.0d * i / sampleRate) * 0.30d;
                    data[i] = (short) java.lang.Math.round(value * 32767.0d);
                }
                this.beepTrack = new android.media.AudioTrack.Builder()
                        .setAudioAttributes(new android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                        .setAudioFormat(new android.media.AudioFormat.Builder()
                                .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build())
                        .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(frames * 2)
                        .build();
                this.beepTrack.write(data, 0, frames);
            }
            this.beepTrack.setLoopPoints(0, this.beepTrack.getBufferSizeInFrames(), -1);
            this.beepTrack.play();
            this.beepOn = true;
        } catch (java.lang.Throwable th) {
            this.beepBroken = true;
            this.beepOn = false;
            android.util.Log.w(TAG, "framing tone failed", th);
        }
    }

    /**
     * The off-centre cue: one low blip every 900 ms while a live face sits outside the window.
     *
     * He asked for this so the two states are always audible without waiting for a spoken line.
     * The centred tone is untouched and means what it always meant. This one is only ever
     * started from a live face box that is not centred, so no face means neither sound, and it
     * obeys the same recording rule as the centred tone: silent during a take unless headphones
     * are plugged in.
     */
    private void startOffCue() {
        if (this.offBroken || this.offCueOn || this.appPaused || this.finished) {
            return;
        }
        if (this.recording && !this.headphonesOn()) {
            return;
        }
        this.offCueOn = true;
        this.offCueSpells++;
        playOffBlip();
        this.ui.postDelayed(this.offCueTick, OFF_GAP_MS);
    }

    private void stopOffCue() {
        if (!this.offCueOn) {
            return;
        }
        this.offCueOn = false;
        this.ui.removeCallbacks(this.offCueTick);
    }

    private final java.lang.Runnable offCueTick = new java.lang.Runnable() {
        @Override // java.lang.Runnable
        public void run() {
            if (!com.instinct.videorecorder.MainActivity.this.offCueOn) {
                return;
            }
            if (com.instinct.videorecorder.MainActivity.this.appPaused || com.instinct.videorecorder.MainActivity.this.finished) {
                com.instinct.videorecorder.MainActivity.this.stopOffCue();
                return;
            }
            if (com.instinct.videorecorder.MainActivity.this.recording && !com.instinct.videorecorder.MainActivity.this.headphonesOn()) {
                com.instinct.videorecorder.MainActivity.this.stopOffCue();
                return;
            }
            com.instinct.videorecorder.MainActivity.this.playOffBlip();
            com.instinct.videorecorder.MainActivity.this.ui.postDelayed(this, OFF_GAP_MS);
        }
    };

    private void playOffBlip() {
        try {
            if (this.offTrack == null) {
                int sampleRate = 44100;
                short[] data = com.instinct.videorecorder.Chime.offCentre(sampleRate);
                this.offTrack = new android.media.AudioTrack.Builder()
                        .setAudioAttributes(new android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                        .setAudioFormat(new android.media.AudioFormat.Builder()
                                .setEncoding(android.media.AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(android.media.AudioFormat.CHANNEL_OUT_MONO).build())
                        .setTransferMode(android.media.AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(data.length * 2)
                        .build();
                this.offTrack.write(data, 0, data.length);
            }
            this.offTrack.stop();
            this.offTrack.reloadStaticData();
            this.offTrack.play();
            this.offCueBlips++;
        } catch (java.lang.Throwable th) {
            this.offBroken = true;
            this.offCueOn = false;
            android.util.Log.w(TAG, "off-centre cue failed", th);
        }
    }

    /** Frees the three tone tracks. Called once, on destroy, so nothing is left holding the mixer. */
    private void releaseToneTracks() {
        android.media.AudioTrack[] tracks = new android.media.AudioTrack[]{this.beepTrack, this.chimeTrack, this.offTrack};
        for (android.media.AudioTrack track : tracks) {
            if (track == null) {
                continue;
            }
            try {
                track.stop();
            } catch (java.lang.Throwable thStop) {
            }
            try {
                track.release();
            } catch (java.lang.Throwable thRelease) {
            }
        }
        this.beepTrack = null;
        this.chimeTrack = null;
        this.offTrack = null;
        this.beepOn = false;
        this.offCueOn = false;
    }

    private void stopBeep() {
        stopOffCue();
        if (!this.beepOn || this.beepTrack == null) {
            return;
        }
        this.beepOn = false;
        try {
            this.beepTrack.stop();
            this.beepTrack.reloadStaticData();
        } catch (java.lang.Throwable th) {
        }
    }

    private synchronized void noteMove(long j, double d) {
        this.moveWin[this.movePos] = d;
        this.moveAt[this.movePos] = j;
        this.movePos = (this.movePos + 1) % this.moveWin.length;
    }

    private synchronized double averageMove(long j) {
        double d = 0.0d;
        int i = 0;
        for (int k = 0; k < this.moveWin.length; k++) {
            if (this.moveAt[k] != 0 && j - this.moveAt[k] <= 10000) {
                d += this.moveWin[k];
                i++;
            }
        }
        return i > 0 ? d / ((double) i) : 0.0d;
    }

    private static long ageMs(long j, long j2) {
        if (j2 <= 0) {
            return -1L;
        }
        long j3 = j - j2;
        return j3 < 0 ? 0L : j3;
    }

    private int dp(int i) {
        return (int) android.util.TypedValue.applyDimension(1, i, getResources().getDisplayMetrics());
    }

    private void buildUi() {
        android.widget.LinearLayout linearLayout = new android.widget.LinearLayout(this);
        this.root = linearLayout;
        linearLayout.setOrientation(1);
        this.root.setBackgroundColor(android.graphics.Color.parseColor("#101014"));
        this.root.setPadding(dp(12), dp(12), dp(12), dp(12));
        android.view.SurfaceView surfaceView = new android.view.SurfaceView(this);
        this.preview = surfaceView;
        android.view.SurfaceHolder holder = surfaceView.getHolder();
        this.holder = holder;
        holder.addCallback(this);
        android.widget.FrameLayout frameLayout = new android.widget.FrameLayout(this);
        frameLayout.addView(this.preview, new android.widget.FrameLayout.LayoutParams(-1, -1));
        // The screen itself is the front camera's light: a white sheet over the preview at full
        // brightness, shown only while it is wanted.
        android.view.View white = new android.view.View(this);
        white.setBackgroundColor(-1);
        white.setVisibility(android.view.View.GONE);
        this.screenLight = white;
        frameLayout.addView(white, new android.widget.FrameLayout.LayoutParams(-1, -1));
        this.root.addView(frameLayout, new android.widget.LinearLayout.LayoutParams(-1, 0, 0.7f));
        this.preview.setImportantForAccessibility(2);
        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        android.widget.LinearLayout linearLayout2 = new android.widget.LinearLayout(this);
        linearLayout2.setOrientation(1);
        scrollView.addView(linearLayout2);
        this.root.addView(scrollView, new android.widget.LinearLayout.LayoutParams(-1, 0, 1.3f));
        android.widget.TextView textView = new android.widget.TextView(this);
        this.status = textView;
        textView.setTextColor(-1);
        this.status.setTextSize(18.0f);
        this.status.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        this.status.setPadding(0, dp(8), 0, dp(8));
        // The guidance is spoken by the app itself. This line is for a sighted helper, so TalkBack
        // is kept off it: two voices reading the same sentence is the clash he reported.
        try {
            this.status.setAccessibilityLiveRegion(0);
            this.status.setImportantForAccessibility(2);
        } catch (java.lang.Throwable th) {
        }
        linearLayout2.addView(this.status);
        android.widget.LinearLayout linearLayout3 = new android.widget.LinearLayout(this);
        this.recordPanel = linearLayout3;
        linearLayout3.setOrientation(1);
        android.widget.TextView textView0 = new android.widget.TextView(this);
        this.elapsedView = textView0;
        textView0.setTextSize(20.0f);
        this.elapsedView.setTextColor(-1);
        this.elapsedView.setFocusable(true);
        this.elapsedView.setFocusableInTouchMode(false);
        this.elapsedView.setImportantForAccessibility(1);
        this.elapsedView.setVisibility(8);
        linearLayout2.addView(this.elapsedView);
        linearLayout2.addView(this.recordPanel);
        // The result of the last photo, as real text he can swipe to and read whenever he likes.
        // It never announces itself: the app's voice says it once at the click, this is the copy
        // he can go back to. Double tapping it speaks it again in the app's own voice.
        android.widget.TextView resultView = new android.widget.TextView(this);
        this.shotResultView = resultView;
        resultView.setTextSize(18.0f);
        resultView.setTextColor(-1);
        resultView.setPadding(0, dp(8), 0, dp(8));
        resultView.setFocusable(true);
        resultView.setFocusableInTouchMode(false);
        resultView.setImportantForAccessibility(1);
        resultView.setClickable(true);
        try {
            resultView.setAccessibilityLiveRegion(0);
        } catch (java.lang.Throwable th) {
        }
        resultView.setOnClickListener(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                if (com.instinct.videorecorder.MainActivity.this.lastShotText.length() > 0) {
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.MainActivity.this.lastShotText);
                }
            }
        });
        android.view.ViewGroup resultParent = (android.view.ViewGroup) this.recordPanel.getParent();
        if (resultParent != null) {
            resultParent.addView(resultView, resultParent.indexOfChild(this.recordPanel), new android.widget.LinearLayout.LayoutParams(-1, -2));
        }
        showShotResult(com.instinct.videorecorder.Lang.tr("Photo result. No photo yet."));
        android.widget.LinearLayout linearLayout4 = new android.widget.LinearLayout(this);
        this.settingsPanel = linearLayout4;
        linearLayout4.setOrientation(1);
        android.widget.TextView textView1 = new android.widget.TextView(this);
        // The header of the language picker stays in Latin letters in every language, like the
        // three names under it, because his TalkBack engine does not voice the other scripts.
        textView1.setText("Guidance language");
        textView1.setContentDescription("Guidance language");
        textView1.setTextColor(-3355444);
        textView1.setTextSize(16.0f);
        this.settingsPanel.addView(textView1);
        this.langSpinner = new android.widget.Spinner(this);
        android.widget.ArrayAdapter arrayAdapter0 = new android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, LANG_UI);
        arrayAdapter0.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.langSpinner.setAdapter((android.widget.SpinnerAdapter) arrayAdapter0);
        this.langSpinner.setSelection(com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.HI ? 1 : com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.GU ? 2 : 0);
        this.langSpinner.setContentDescription("Guidance language: " + com.instinct.videorecorder.Lang.name(com.instinct.videorecorder.Lang.current));
        this.langSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { // from class: com.instinct.videorecorder.MainActivity.21
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(android.widget.AdapterView<?> adapterView, android.view.View view, int i, long j) {
                if (!com.instinct.videorecorder.MainActivity.this.langListenerReady) {
                    return;
                }
                com.instinct.videorecorder.MainActivity.this.noteTouch();
                com.instinct.videorecorder.MainActivity.this.setLanguage(i);
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(android.widget.AdapterView<?> adapterView) {
            }
        });
        this.settingsPanel.addView(this.langSpinner);
        android.widget.TextView textView2 = new android.widget.TextView(this);
        trLabel(textView2, "Quality");
        textView2.setTextColor(-3355444);
        textView2.setTextSize(16.0f);
        this.settingsPanel.addView(textView2);
        this.quality = new android.widget.Spinner(this);
        android.widget.ArrayAdapter arrayAdapter = new android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, trAll(QUALITY_UI));
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.quality.setAdapter((android.widget.SpinnerAdapter) arrayAdapter);
        this.quality.setSelection(0);
        this.quality.setContentDescription("Quality. High 1080p is the default");
        this.quality.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { // from class: com.instinct.videorecorder.MainActivity.3
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(android.widget.AdapterView<?> adapterView, android.view.View view, int i, long j) {
                if (com.instinct.videorecorder.MainActivity.this.relabelling) {
                    return;
                }
                com.instinct.videorecorder.MainActivity.this.qualitySel = i;
                com.instinct.videorecorder.MainActivity.this.noteTouch();
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(android.widget.AdapterView<?> adapterView) {
            }
        });
        this.settingsPanel.addView(this.quality);
        android.widget.TextView textView3 = new android.widget.TextView(this);
        trLabel(textView3, "Guidance repeat speed");
        textView3.setTextColor(-3355444);
        textView3.setTextSize(16.0f);
        this.settingsPanel.addView(textView3);
        this.repeatSpinner = new android.widget.Spinner(this);
        android.widget.ArrayAdapter arrayAdapter2 = new android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, trAll(REPEAT_UI));
        arrayAdapter2.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        this.repeatSpinner.setAdapter((android.widget.SpinnerAdapter) arrayAdapter2);
        this.repeatSpinner.setSelection(this.repeatIndex);
        this.repeatSpinner.setContentDescription("Guidance repeat speed. Default, as fast as possible, with no gaps");
        this.repeatSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() { // from class: com.instinct.videorecorder.MainActivity.4
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(android.widget.AdapterView<?> adapterView, android.view.View view, int i, long j) {
                if (com.instinct.videorecorder.MainActivity.this.relabelling) {
                    return;
                }
                com.instinct.videorecorder.MainActivity.this.repeatIndex = i;
                com.instinct.videorecorder.MainActivity.this.getSharedPreferences("vr", 0).edit().putInt("repeat_index", i).apply();
                com.instinct.videorecorder.MainActivity.this.noteTouch();
                com.instinct.videorecorder.MainActivity.this.quietUntil = android.os.SystemClock.uptimeMillis() + 400;
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.REPEAT_WORDS[i]));
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(android.widget.AdapterView<?> adapterView) {
            }
        });
        this.settingsPanel.addView(this.repeatSpinner);
        android.widget.CheckBox checkBox = new android.widget.CheckBox(this);
        this.soundBox = checkBox;
        trLabel(checkBox, "Record sound");
        this.soundBox.setChecked(true);
        this.soundBox.setTextColor(-1);
        this.soundBox.setTextSize(18.0f);
        this.settingsPanel.addView(this.soundBox);
        android.widget.CheckBox vibrateCheck = new android.widget.CheckBox(this);
        this.vibrateBox = vibrateCheck;
        trLabel(vibrateCheck, "Vibrate once when the face comes to the centre");
        this.vibrateBox.setChecked(this.vibrateOn);
        this.vibrateBox.setTextColor(-1);
        this.vibrateBox.setTextSize(18.0f);
        this.vibrateBox.setOnClickListener(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity mainActivity = com.instinct.videorecorder.MainActivity.this;
                mainActivity.vibrateOn = mainActivity.vibrateBox.isChecked();
                com.instinct.videorecorder.MainActivity.this.prefs.edit().putBoolean("vibrate", com.instinct.videorecorder.MainActivity.this.vibrateOn).commit();
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.vibrateOn ? "Vibration on." : "Vibration off."));
            }
        });
        this.settingsPanel.addView(this.vibrateBox);
        android.widget.CheckBox loudCheck = new android.widget.CheckBox(this);
        this.loudBox = loudCheck;
        startTilt();
        trLabel(loudCheck, "Loud mode");
        this.loudMode = this.prefs.getBoolean("loud", false);
        this.loudBox.setChecked(this.loudMode);
        this.loudBox.setTextColor(-1);
        this.loudBox.setTextSize(18.0f);
        this.loudBox.setOnClickListener(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.loudMode = com.instinct.videorecorder.MainActivity.this.loudBox.isChecked();
                com.instinct.videorecorder.MainActivity.this.prefs.edit().putBoolean("loud", com.instinct.videorecorder.MainActivity.this.loudMode).commit();
                com.instinct.videorecorder.MainActivity.this.applyLoud();
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.loudMode ? "Loud mode on. Guidance and tones will be as loud as the phone allows." : "Loud mode off."));
            }
        });
        this.settingsPanel.addView(this.loudBox);
        // His own request: a real switch for the photo flashlight, reachable and labelled, that
        // reads its state out on focus and on change. Auto by default, because a black photo in a
        // dark room is the case this is for.
        android.widget.CheckBox flashCheck = new android.widget.CheckBox(this);
        this.flashBox = flashCheck;
        trLabel(flashCheck, "Flashlight for photos");
        this.flashAuto = this.prefs.getBoolean("flash_auto", true);
        flashCheck.setChecked(this.flashAuto);
        flashCheck.setTextColor(-1);
        flashCheck.setTextSize(18.0f);
        flashCheck.setOnFocusChangeListener(new android.view.View.OnFocusChangeListener() {
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(android.view.View view, boolean hasFocus) {
                if (hasFocus) {
                    com.instinct.videorecorder.MainActivity.this.updateFlashLabel();
                }
            }
        });
        flashCheck.setOnClickListener(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.flashAuto = com.instinct.videorecorder.MainActivity.this.flashBox.isChecked();
                com.instinct.videorecorder.MainActivity.this.prefs.edit().putBoolean("flash_auto", com.instinct.videorecorder.MainActivity.this.flashAuto).commit();
                com.instinct.videorecorder.MainActivity.this.updateFlashLabel();
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.flashAuto
                        ? "Flashlight on auto. It fires only when the light is low."
                        : "Flashlight off."));
            }
        });
        this.updateFlashLabel();
        this.settingsPanel.addView(flashCheck);
        // The light while recording: torch on the back camera, white screen on the front one.
        android.widget.CheckBox videoLightCheck = new android.widget.CheckBox(this);
        this.videoLightBox = videoLightCheck;
        trLabel(videoLightCheck, "Keep a light on while recording");
        this.videoLight = this.prefs.getBoolean("video_light", false);
        videoLightCheck.setChecked(this.videoLight);
        videoLightCheck.setTextColor(-1);
        videoLightCheck.setTextSize(18.0f);
        videoLightCheck.setOnFocusChangeListener(new android.view.View.OnFocusChangeListener() {
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(android.view.View view, boolean hasFocus) {
                if (hasFocus) {
                    com.instinct.videorecorder.MainActivity.this.updateVideoLightLabel();
                }
            }
        });
        videoLightCheck.setOnClickListener(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.videoLight = com.instinct.videorecorder.MainActivity.this.videoLightBox.isChecked();
                com.instinct.videorecorder.MainActivity.this.prefs.edit().putBoolean("video_light", com.instinct.videorecorder.MainActivity.this.videoLight).commit();
                com.instinct.videorecorder.MainActivity.this.updateVideoLightLabel();
                com.instinct.videorecorder.MainActivity.this.applyVideoLight();
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(com.instinct.videorecorder.MainActivity.this.videoLight
                        ? "Light while recording on. The back camera keeps its light on, the front camera turns the screen white."
                        : "Light while recording off."));
            }
        });
        this.updateVideoLightLabel();
        this.settingsPanel.addView(videoLightCheck);
        // How long the face must hold still before the automatic shot fires.
        android.widget.TextView settleLabel = new android.widget.TextView(this);
        trLabel(settleLabel, "Automatic photo wait");
        settleLabel.setTextColor(-3355444);
        settleLabel.setTextSize(16.0f);
        this.settingsPanel.addView(settleLabel);
        this.autoSettleMode = this.prefs.getInt("auto_settle", 1);
        android.widget.Spinner settleSpinner = new android.widget.Spinner(this);
        android.widget.ArrayAdapter settleAdapter = new android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, trAll(AUTO_SETTLE_UI));
        settleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        settleSpinner.setAdapter((android.widget.SpinnerAdapter) settleAdapter);
        settleSpinner.setSelection(this.autoSettleMode);
        settleSpinner.setContentDescription(com.instinct.videorecorder.Lang.tr(this.autoSettleMode == 0
                ? "Automatic photo wait: quick, about half a second"
                : "Automatic photo wait: a few seconds, until the face is steady"));
        settleSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(android.widget.AdapterView<?> adapterView, android.view.View view, int i, long j) {
                if (com.instinct.videorecorder.MainActivity.this.relabelling) {
                    return;
                }
                com.instinct.videorecorder.MainActivity.this.autoSettleMode = i;
                com.instinct.videorecorder.MainActivity.this.prefs.edit().putInt("auto_settle", i).commit();
                com.instinct.videorecorder.MainActivity.this.noteTouch();
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr(i == 0
                        ? "Automatic photo wait: quick, about half a second."
                        : "Automatic photo wait: a few seconds, until your face is steady."));
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(android.widget.AdapterView<?> adapterView) {
            }
        });
        this.settingsPanel.addView(settleSpinner);
        // The old "Swap left and right" checkbox is gone: it was impossible to explain to a blind
        // user, and getting it wrong flips every left and right instruction. The app now always
        // mirrors the front camera, which is the setting that was correct on his phone.
        this.btnWhere = addButton(this.recordPanel, "Where is my face now?");
        this.btnDiagnose = addButton(this.recordPanel, "What does the camera see?");
        // 8.29: one report, one button. The short report is gone, and the full report is pinned at
        // the top of the main screen where the short one used to be.
        this.btnFullReport = addButton(this.recordPanel, "Send full diagnostic report");
        android.view.ViewGroup reportParent = (android.view.ViewGroup) this.btnFullReport.getParent();
        if (reportParent != null) {
            reportParent.removeView(this.btnFullReport);
        }
        android.widget.LinearLayout.LayoutParams reportParams = new android.widget.LinearLayout.LayoutParams(-1, dp(52));
        this.root.addView(this.btnFullReport, 0, reportParams);
        this.reportInResult = false;
        this.btnStart = addButton(this.recordPanel, "Start recording");
        this.btnPause = addButton(this.recordPanel, "Pause recording");
        this.btnStop = addButton(this.recordPanel, "Stop recording");
        android.widget.Button addButton = addButton(this.recordPanel, "Switch to back camera");
        this.btnFlip = addButton;
        addButton.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity mainActivity = com.instinct.videorecorder.MainActivity.this;
                mainActivity.facing = mainActivity.facing == 1 ? 0 : 1;
                com.instinct.videorecorder.MainActivity.this.updateFlipLabel();
                com.instinct.videorecorder.MainActivity.this.openCamera();
            }
        }));
        // The mode switch sits beside the camera switch and behaves the same way: the label
        // names the mode it will put him into. Video is the default on every open.
        this.btnMode = addButton(this.recordPanel, "Photo mode");
        this.btnMode.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.setPhotoMode(!com.instinct.videorecorder.MainActivity.this.photoMode);
            }
        }));
        this.btnAuto = addButton(this.recordPanel, "Auto photo off");
        this.btnAuto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.setAutoPhoto(!com.instinct.videorecorder.MainActivity.this.autoPhoto);
            }
        }));
        this.btnShot = addButton(this.recordPanel, "Take a photo");
        this.btnShot.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.takePhoto();
            }
        }));
        // A photo stays inside the app until he saves it. Nothing goes into the gallery by itself.
        // The way out of the silence after a shot: his own press puts the guidance back on.
        this.btnAnotherPhoto = addButton(this.recordPanel, "Take another photo");
        this.btnAnotherPhoto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.resumeGuidance();
            }
        }));
        this.btnSavePhoto = addButton(this.recordPanel, "Save photo to phone");
        this.btnSavePhoto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.saveLastPhoto();
            }
        }));
        this.btnDelPhoto = addButton(this.recordPanel, "Delete the last photo");
        this.btnDelPhoto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.deleteLastPhoto();
            }
        }));
        this.btnSharePhoto = addButton(this.recordPanel, "Share photo");
        this.btnSharePhoto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.shareLastPhoto();
            }
        }));
        this.btnNamePhoto = addButton(this.recordPanel, "Name this photo");
        this.btnNamePhoto.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.nameLastPhoto();
            }
        }));
        this.btnShareRec = addButton(this.recordPanel, "Share the last recording");
        this.btnShareRec.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.shareLastRecording();
            }
        }));
        this.btnStart.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.startRecording();
            }
        }));
        this.btnPause.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.pauseOrResume();
            }
        }));
        this.btnStop.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.stopRecording();
            }
        }));
        this.btnWhere.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                java.lang.String str;
                if (com.instinct.videorecorder.MainActivity.this.lastVerdictText != null) {
                    str = com.instinct.videorecorder.MainActivity.this.lastVerdictText;
                } else {
                    str = "No face in view yet. Point the camera at your face.";
                }
                com.instinct.videorecorder.MainActivity.this.say(str);
            }
        }));
        this.btnDiagnose.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.speakDiagnostics();
            }
        }));
        this.btnFullReport.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.shareFullReport();
            }
        }));
        android.widget.LinearLayout linearLayout5 = new android.widget.LinearLayout(this);
        this.resultPanel = linearLayout5;
        linearLayout5.setOrientation(1);
        this.resultPanel.setVisibility(8);
        linearLayout2.addView(this.resultPanel);
        // ---- Settings screen ----------------------------------------------------------
        android.widget.LinearLayout screen = new android.widget.LinearLayout(this);
        this.settingsScreen = screen;
        screen.setOrientation(1);
        screen.setVisibility(8);
        android.widget.TextView heading = new android.widget.TextView(this);
        this.settingsHeading = heading;
        heading.setText(com.instinct.videorecorder.Lang.tr("Settings"));
        heading.setContentDescription(com.instinct.videorecorder.Lang.tr("Settings"));
        heading.setTextColor(-1);
        heading.setTextSize(22.0f);
        heading.setFocusable(true);
        heading.setFocusableInTouchMode(true);
        screen.addView(heading);
        android.widget.Button back = addButton(screen, "Back to the main screen");
        this.btnSettingsBack = back;
        back.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.showSettings(false);
            }
        }));
        // The settings panel and the four report and helper buttons move in here.
        if (this.settingsPanel.getParent() != null) {
            ((android.view.ViewGroup) this.settingsPanel.getParent()).removeView(this.settingsPanel);
        }
        screen.addView(this.settingsPanel);
        android.view.View[] intoSettings = new android.view.View[]{this.btnAuto, this.btnWhere, this.btnDiagnose};
        for (int si = 0; si < intoSettings.length; si++) {
            if (intoSettings[si] != null && intoSettings[si].getParent() != null) {
                ((android.view.ViewGroup) intoSettings[si].getParent()).removeView(intoSettings[si]);
            }
            if (intoSettings[si] != null) {
                screen.addView(intoSettings[si]);
            }
        }
        linearLayout2.addView(screen);
        // The one door to it, at the top of the main screen above the mode switches.
        android.widget.Button settingsButton = addButton(this.recordPanel, "Settings");
        this.btnSettings = settingsButton;
        this.recordPanel.removeView(settingsButton);
        this.recordPanel.addView(settingsButton, 0, new android.widget.LinearLayout.LayoutParams(-1, dp(52)));
        settingsButton.setOnClickListener(click(new android.view.View.OnClickListener() {
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.showSettings(true);
            }
        }));
        android.widget.VideoView videoView = new android.widget.VideoView(this);
        this.player = videoView;
        videoView.setLayoutParams(new android.widget.LinearLayout.LayoutParams(-1, dp(220)));
        this.player.setImportantForAccessibility(2);
        this.player.setOnCompletionListener(new android.media.MediaPlayer.OnCompletionListener() { // from class: com.instinct.videorecorder.MainActivity.13
            @Override // android.media.MediaPlayer.OnCompletionListener
            public void onCompletion(android.media.MediaPlayer mediaPlayer) {
                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Playback finished."));
            }
        });
        this.resultPanel.addView(this.player);
        android.widget.Button addButton2 = addButton(this.resultPanel, "Play the recording");
        this.btnPlay = addButton2;
        addButton2.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                try {
                    com.instinct.videorecorder.MainActivity.this.player.start();
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Playing."));
                } catch (java.lang.Exception e) {
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("The recording could not be played."));
                }
            }
        }));
        android.widget.Button addButton3 = addButton(this.resultPanel, "Pause the recording");
        this.btnPausePlay = addButton3;
        addButton3.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                try {
                    com.instinct.videorecorder.MainActivity.this.player.pause();
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Playback paused."));
                } catch (java.lang.Exception e) {
                }
            }
        }));
        this.btnSave = addButton(this.resultPanel, "Save video to phone");
        this.btnShare = addButton(this.resultPanel, "Share video");
        this.btnAgain = addButton(this.resultPanel, "Record another video");
        this.btnSave.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.16
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.saveToGallery();
            }
        }));
        this.btnShare.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.17
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.shareVideo();
            }
        }));
        this.btnAgain.setOnClickListener(click(new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.18
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.showRecordPanel();
                com.instinct.videorecorder.MainActivity.this.openCamera();
            }
        }));
        setContentView(this.root);
        this.langListenerReady = true;
        updateUi();
    }

    private final java.util.ArrayList<android.widget.TextView> trViews = new java.util.ArrayList<>();
    private final java.util.ArrayList<java.lang.String> trKeys = new java.util.ArrayList<>();
    private android.widget.Spinner langSpinner;
    private boolean langListenerReady = false;
    private volatile boolean detectorFailSaid = false;
    private final com.instinct.videorecorder.CountGate countGate = new com.instinct.videorecorder.CountGate();
    private android.widget.TextView elapsedView;
    private int elapsedShown = -1;
    private long startFreeBytes = -1L;
    private java.lang.String freeSpaceSource = "";
    private java.lang.String startFreeSource = "";
    private long startFreeWanted = -1L;
    private long lastTakeMs = -1L;
    private long lastWallMs = -1L;
    private long lastDropMs = 0L;
    private boolean lastTakePlayable;
    private int ttsInitError = 0;
    private boolean ttsRetried;
    private java.lang.String engineNameForReport;
    private long lastCentredAt;
    private int cropPassRuns;
    private boolean headphonesSeen;
    private volatile java.lang.String earphoneType = "none";
    /**
     * True between onPause and onResume, and true for good once onDestroy has run.
     *
     * Every sound this app makes is gated on these two. A frame that was already inside the
     * analysis pipeline when the app was closed could still reach the UI thread afterwards and
     * start a tone, and nothing in the teardown cancelled the repeating blip, so the beat
     * outlived the app. Close all now ends it because nothing may start or reschedule a tone
     * once either flag is set.
     */
    private volatile boolean appPaused;
    private volatile boolean finished;
    private android.media.AudioDeviceCallback audioDeviceCallback;
    private int quietSkips;
    private int cropPassHits;
    private final com.instinct.videorecorder.CentreCueGate cueGate = new com.instinct.videorecorder.CentreCueGate();
    private android.media.AudioTrack chimeTrack;
    private android.media.AudioTrack beepTrack;
    private boolean beepOn;
    private boolean beepBroken;
    private boolean chimeBroken;
    private boolean relabelling = false;
    static final java.lang.String[] QUALITY_UI = {"High, 1080p", "Medium, 720p", "Low, 480p"};
    static final java.lang.String[] REPEAT_UI = {"As fast as possible", "Every 1 second", "Every 2 seconds", "Every 4 seconds"};
    static final java.lang.String[] LANG_UI = {"English", "Hindi", "Gujarati"};

    /** Opens or closes the Settings screen. Nothing is hidden behind a gesture. */
    private void showSettings(boolean on) {
        if (this.settingsScreen == null || this.recordPanel == null) {
            return;
        }
        if (on) {
            this.resultWasVisible = this.resultPanel != null && this.resultPanel.getVisibility() == 0;
            this.recordPanel.setVisibility(8);
            if (this.resultPanel != null) {
                this.resultPanel.setVisibility(8);
            }
            this.settingsScreen.setVisibility(0);
            say(com.instinct.videorecorder.Lang.tr("Settings."));
            if (this.settingsHeading != null) {
                this.settingsHeading.requestFocus();
            }
        } else {
            this.settingsScreen.setVisibility(8);
            this.recordPanel.setVisibility(0);
            if (this.resultWasVisible && this.resultPanel != null) {
                this.resultPanel.setVisibility(0);
            }
            say(com.instinct.videorecorder.Lang.tr("Main screen."));
            if (this.btnSettings != null) {
                this.btnSettings.requestFocus();
            }
        }
    }

    private void trLabel(android.widget.TextView textView, java.lang.String str) {
        textView.setText(com.instinct.videorecorder.Lang.tr(str));
        textView.setContentDescription(com.instinct.videorecorder.Lang.tr(str));
        applyTextLocale(textView);
        this.trViews.add(textView);
        this.trKeys.add(str);
    }

    /** Tells the platform which language this label is written in, so the voice matches the words. */
    private void applyTextLocale(android.widget.TextView textView) {
        try {
            java.util.Locale locale = com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.HI ? new java.util.Locale("hi", "IN") : com.instinct.videorecorder.Lang.current == com.instinct.videorecorder.Lang.GU ? new java.util.Locale("gu", "IN") : java.util.Locale.ENGLISH;
            textView.setTextLocale(locale);
        } catch (java.lang.Throwable th) {
        }
    }

    private java.lang.String[] trAll(java.lang.String[] strArr) {
        java.lang.String[] out = new java.lang.String[strArr.length];
        for (int i = 0; i < strArr.length; i++) {
            out[i] = com.instinct.videorecorder.Lang.tr(strArr[i]);
        }
        return out;
    }

    private void rebuildSpinner(android.widget.Spinner spinner, java.lang.String[] strArr) {
        if (spinner == null) {
            return;
        }
        int selectedItemPosition = spinner.getSelectedItemPosition();
        android.widget.ArrayAdapter arrayAdapter = new android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, trAll(strArr));
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter((android.widget.SpinnerAdapter) arrayAdapter);
        if (selectedItemPosition >= 0) {
            spinner.setSelection(selectedItemPosition);
        }
    }

    /**
     * Names the camera the button will switch to, and tells the screen reader so.
     *
     * The label used to be set once when the screen was built, and the translation pass put the
     * original English key back on every rebuild, so it read "Switch to back camera" whatever
     * camera was in use. It is now worked out from the camera actually in use, at the moment of
     * the switch and on every rebuild, and when the words change it is announced, because
     * TalkBack only reads a button when it gains focus and he never leaves this one focused.
     */
    private void updateFlipLabel() {
        if (this.btnFlip == null) {
            return;
        }
        java.lang.String label = com.instinct.videorecorder.Lang.tr(this.facing == 1 ? "Switch to back camera" : "Switch to front camera");
        boolean changed = !label.equals(this.lastFlipLabel);
        this.lastFlipLabel = label;
        this.btnFlip.setText(label);
        this.btnFlip.setContentDescription(label);
        applyTextLocale(this.btnFlip);
        if (changed && this.btnFlip.isShown()) {
            try {
                this.btnFlip.announceForAccessibility(label);
            } catch (java.lang.Throwable th) {
            }
        }
    }

    private void relabel() {
        this.relabelling = true;
        for (int i = 0; i < this.trViews.size(); i++) {
            android.widget.TextView textView = this.trViews.get(i);
            java.lang.String text = com.instinct.videorecorder.Lang.tr(this.trKeys.get(i));
            textView.setText(text);
            textView.setContentDescription(text);
            applyTextLocale(textView);
        }
        updateFlipLabel();
        rebuildSpinner(this.quality, QUALITY_UI);
        rebuildSpinner(this.repeatSpinner, REPEAT_UI);
        if (this.quality != null) {
            this.quality.setContentDescription(com.instinct.videorecorder.Lang.tr("Quality"));
        }
        if (this.repeatSpinner != null) {
            this.repeatSpinner.setContentDescription(com.instinct.videorecorder.Lang.tr("Guidance repeat speed"));
        }
        if (this.langSpinner != null) {
            this.langSpinner.setContentDescription("Guidance language: " + com.instinct.videorecorder.Lang.name(com.instinct.videorecorder.Lang.current));
        }
        if (this.elapsedView != null && this.elapsedShown >= 0) {
            java.lang.String text2 = com.instinct.videorecorder.Lang.elapsedText(this.elapsedShown);
            this.elapsedView.setText(text2);
            this.elapsedView.setContentDescription(text2);
            applyTextLocale(this.elapsedView);
        }
        this.relabelling = false;
        updateUi();
    }

    private void setLanguage(int i) {
        int i2 = i == 1 ? com.instinct.videorecorder.Lang.HI : i == 2 ? com.instinct.videorecorder.Lang.GU : com.instinct.videorecorder.Lang.EN;
        if (i2 == com.instinct.videorecorder.Lang.current) {
            return;
        }
        com.instinct.videorecorder.Lang.current = i2;
        applySpeechLanguage();
        this.prefs.edit().putInt("lang", i2).apply();
        relabel();
        this.lastGuideText = null;
        this.lastVerdictText = null;
        this.lastSummary = "";
        this.spokenKey = "";
        this.pendingCountText = "";
        this.status.setText("");
        say(com.instinct.videorecorder.Lang.tr(i2 == com.instinct.videorecorder.Lang.HI ? "Guidance will now be spoken in Hindi." : i2 == com.instinct.videorecorder.Lang.GU ? "Guidance will now be spoken in Gujarati." : "Guidance will now be spoken in English."));
    }

    private android.widget.Button addButton(android.widget.LinearLayout linearLayout, java.lang.String str) {
        android.widget.Button button = new android.widget.Button(this);
        trLabel(button, str);
        button.setTextSize(18.0f);
        button.setAllCaps(false);
        android.widget.LinearLayout.LayoutParams layoutParams = new android.widget.LinearLayout.LayoutParams(-1, dp(60));
        layoutParams.topMargin = dp(6);
        linearLayout.addView(button, layoutParams);
        return button;
    }

    private android.view.View.OnClickListener click(final android.view.View.OnClickListener onClickListener) {
        return new android.view.View.OnClickListener() { // from class: com.instinct.videorecorder.MainActivity.19
            @Override // android.view.View.OnClickListener
            public void onClick(android.view.View view) {
                com.instinct.videorecorder.MainActivity.this.noteTouch();
                onClickListener.onClick(view);
            }
        };
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void noteTouch() {
        this.quietUntil = android.os.SystemClock.uptimeMillis() + QUIET_AFTER_TOUCH;
    }

    /** Saves where and how far he is now, so he can be walked back to it later. */

    /**
     * Speaks a line that must wait its turn behind the guidance: the status sentence, the
     * walk back to a saved spot, the second-face warning, the camera report. Guidance is
     * never interrupted or replaced by any of these.
     */
    private final java.util.ArrayDeque<java.lang.String> sayQueue = new java.util.ArrayDeque<>();

    /**
     * Puts a line in the queue for the next speech slot. It is not announced straight away:
     * announcing on top of a guidance line is how the face count got lost before, because the
     * screen reader takes one line at a time and drops the second.
     */
    private void sayQueued(java.lang.String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        synchronized (this.sayQueue) {
            if (this.sayQueue.size() >= 4) {
                this.sayQueue.pollFirst();
            }
            this.sayQueue.addLast(str);
        }
    }

    /** Takes the next queued line, or null when there is none. */
    /** Roughly whether the last line is still being spoken, since the screen reader gives no callback. */
    private boolean speechBusy(long now) {
        long expected = 350L + (62L * this.lastSpeakChars);
        if (expected > 15000L) {
            expected = 15000L;
        }
        return now - this.lastSpeakAt < expected;
    }

    private java.lang.String takeQueued() {
        synchronized (this.sayQueue) {
            return this.sayQueue.pollFirst();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /**
     * One voice: the app's own, whether or not TalkBack is on.
     *
     * He asked for this in so many words: the app speaks the guidance, TalkBack stops speaking it.
     * TalkBack still reads the buttons and the controls, which is how he navigates; it is only the
     * guidance that comes from here. The accessibility announcement is now the fallback for the
     * one case where the app's own voice is not ready yet, never a second voice beside it.
     */
    public void say(java.lang.String str) {
        this.status.setText(str);
        android.speech.tts.TextToSpeech textToSpeech = this.tts;
        if (this.ttsReady && textToSpeech != null) {
            this.utterSeq++;
            this.lastSpeakChars = str.length();
            textToSpeech.speak(str, 0, null, "vr" + this.utterSeq);
        } else {
            this.status.announceForAccessibility(str);
        }
        this.lastSayAt = android.os.SystemClock.uptimeMillis();
    }

    /** The report button now stays at the top of the screen, so this only records the state. */
    private void moveReportButton(boolean z) {
        this.reportInResult = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logEvent(java.lang.String str) {
        try {
            this.eventLog.add(new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(new java.util.Date()) + " " + str);
            if (this.eventLog.size() > 40) {
                this.eventLog.remove(0);
            }
        } catch (java.lang.Throwable th) {
        }
    }

    private java.lang.String buildReport() {
        java.lang.String str;
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        sb.append("Video recorder diagnostic report\n");
        try {
            android.content.pm.PackageInfo packageInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            sb.append("App: version ").append(packageInfo.versionName).append(", versionCode ").append(packageInfo.versionCode).append("\n");
        } catch (java.lang.Throwable th) {
            sb.append("App: version could not be read\n");
        }
        // Answers first: a report that gets cut in transit must cost us detail, not answers.
        sb.append("ANSWERS FIRST\n");
        sb.append("Photo mode: ").append(this.photoMode ? "on" : "off").append(", auto ").append(this.autoPhoto ? "on" : "off").append(", still size ").append(this.photoSize == null ? "none" : this.photoSize.getWidth() + "x" + this.photoSize.getHeight()).append(", photos taken ").append(this.photosTaken).append(", failed ").append(this.photosFailed).append(", last ").append(this.lastPhotoName == null ? "none" : this.lastPhotoName).append("\n");
        sb.append("Move tone: centred ").append(660).append(" Hz steady, off-centre ").append(220).append(" Hz blip, both mono so any route or speaker carries them, no panning anywhere\n");
        sb.append("Phone tilt: ").append(this.deviceRollKnown ? java.lang.Math.round(this.deviceRoll) + " degrees" : "no sensor reading").append(", loud mode ").append(this.loudMode ? "on" : "off").append("\n");
        sb.append("Centre word: said ").append(this.centreWordsSpoken).append(" times, protected from a cut ").append(this.centreWordsProtected).append(" times, automatic status summaries now off\n");
        sb.append("Speech cuts held off because the line had just started: ").append(this.speechCutsHeldOff).append(" times\n");
        sb.append("Light announcements: ").append(this.lightChangesSeen).append(" changes of light seen, spoken ").append(this.lightAnnouncements).append(" times, ").append(this.lightAnnouncementsSkipped).append(" skipped because the last one was under 8 seconds ago, ").append(this.lightAnnouncementsDropped).append(" dropped because the camera was quiet or a photo was being handled; automatic shots that fired while the words for that frame did not say centred ").append(this.autoFiredInMargin).append("\n");
        sb.append("Speech: summaries that interrupted a guidance line ").append(this.summaryInterrupts).append(", lines held near the boundary ").append(this.speakHeldAtBoundary).append(", speech cut on a state change ").append(this.speechCutOnFlip).append(", new lines queued behind a line that had just started ").append(this.speechQueuedBehind).append(", old lines replaced after 1.2 s ").append(this.speechCutOnNewLine).append("\n");
        sb.append("Camera report button: ").append(this.diagChars > 0 ? this.diagChars + " characters, utterance vrd" + this.diagUtterStart + " to vrd" + this.utterSeq : "not pressed yet").append("\n");
        sb.append("Automatic photo band: the centre band, the same one as the tone and the word, with no tighter gate\n");
        sb.append("Automatic photo: armed ").append(this.autoArmedCount).append(" times, fired ").append(this.autoFired)
                .append(" times, refused by the camera ").append(this.autoRefused)
                .append(", held back while the face stayed in the band ").append(this.autoHeldInBand)
                .append(" times, frames waited because the camera was busy ").append(this.autoWaitedForCamera)
                .append(", frames where the face box dropped out ").append(this.autoFrameDrops)
                .append(", photos actually written ").append(this.photosTaken)
                .append(", counters agree ").append(this.autoFired <= this.photosTaken ? "yes" : "NO, more fires than photos").append("\n");
        sb.append("Automatic photo wait: ").append(this.autoSettleMode == 0 ? "quick, about half a second" : "a few seconds, until the face is steady")
                .append(", waits restarted by movement ").append(this.autoSettleRestarts).append("\n");
        sb.append("Report delivery: when he last pressed the report button, his phone advertised these apps for a text share: ").append(this.shareTargetsReport).append("; reports sent to Telegram ").append(this.telegramShares).append(" times, to Instinct ").append(this.instinctShares).append(" times, and the Android chooser is used only when neither is there\n");
        sb.append("Still photo turned before analysis: ").append(this.stillTurnUsed).append(" degrees (EXIF plus the quarter turn the frame needs)\n");
        sb.append("Face found in the still by the detector: ").append(this.stillDetectorFaces).append(" times (used only when the live box was lost at the shot)\n");
        sb.append("Photo result line written ").append(this.photoResultWrites).append(" times, analysis faults ").append(this.photoResultFaults).append("\n");
        sb.append("Photo result on screen: ").append(this.lastShotText.length() > 0 ? this.lastShotText : "nothing yet").append("\n");
        sb.append("Guidance voice: the app's own engine only; accessibility announcements only while the engine is not ready\n");
        sb.append("TalkBack: touch exploration ").append(this.touchExploration ? "on" : "off").append(", centre band across ").append(pct(com.instinct.videorecorder.Guide.DEAD_X)).append(" down ").append(pct(com.instinct.videorecorder.Guide.DEAD_Y)).append("\n");
        sb.append("Centre now: ").append(this.centredNow ? "inside the band" : "outside the band").append(", across ").append(pct(this.curDx)).append(", down ").append(pct(this.curDy)).append(", entries ").append(this.centredEntries).append(", tone ").append(this.centredTones).append(", off blips ").append(this.offCueBlips).append(", dark warning ").append(this.darkState ? "on" : "off").append("\n");
        sb.append("Voice: ").append(this.ttsReady ? "app engine ready" : "engine not ready").append(", lines handed to speech ").append(this.utterSeq).append(", started ").append(this.utterStarted).append(", cuts on a state change ").append(this.speechCutOnFlip).append(", queued behind a fresh line ").append(this.speechQueuedBehind).append(", summaries interrupting ").append(this.summaryInterrupts).append(", held near the boundary ").append(this.speakHeldAtBoundary).append("\n");
        sb.append("JPEG sizes the camera offers: ").append(this.jpegSizeList.length() > 0 ? this.jpegSizeList : "not read yet").append("\n");
        sb.append("High resolution JPEG sizes: ").append(this.highResList.length() > 0 ? this.highResList : "not read yet").append("\n");
        sb.append("Face mapping on the still: ").append(this.mapUsed).append(", live face light at the shot ").append(this.shotLiveLuma).append("\n");
        sb.append("Last photo written: ").append(this.lastPhotoDims).append(", via ").append(this.lastShotHighRes ? "the large still" : "the ordinary capture").append("\n");
        sb.append("Large still attempts this session: ").append(this.highResTried.length() == 0 ? "none yet" : this.highResTried).append("\n");
        sb.append("Large still size: ").append(this.highResSize == null ? "none offered by the camera" : this.highResSize.getWidth() + "x" + this.highResSize.getHeight()).append(", path ").append(this.highResBroken ? "given up for this session after a failure" : "in use").append("\n");
        sb.append("Ordinary still size, used only when the large still is unavailable: ").append(this.photoSize == null ? "none" : this.photoSize.getWidth() + "x" + this.photoSize.getHeight()).append(", because ").append(this.sizeChoiceWhy.length() > 0 ? this.sizeChoiceWhy : "not chosen yet").append("\n");
        sb.append("Flashlight: ").append(!this.flashAvailable ? "this camera has no flash" : (this.flashAuto ? "auto, fires when the light is under 80" : "off"))
                .append(", fires so far ").append(this.flashFires).append(", camera in use ").append(this.facing == 1 ? "front" : "back").append("\n");
        sb.append("Sound route: every sound uses the media stream so it follows the connected device - earphones now ")
                .append(this.headphonesOn() ? this.earphoneType : "none, the phone speaker")
                .append(", route changes seen ").append(this.routeChanges).append("\n");
        sb.append("Light while recording: ").append(this.videoLight ? "on" : "off")
                .append(", torch held now ").append(this.torchHeld ? "yes" : "no")
                .append(", torch refused ").append(this.torchRefusals).append(" times")
                .append(", screen light used ").append(this.screenLightUses).append(" times")
                .append(", camera in use ").append(this.facing == 1 ? "front, no LED" : "back").append("\n");
        sb.append("Photo failures: ").append(this.photosFailed).append(" lost of ").append(this.photosTaken + this.photosFailed)
                .append(" attempts, by stage - capture request ").append(this.failCapture)
                .append(", large still save ").append(this.failLargeSave)
                .append(", ordinary save ").append(this.failOrdSave)
                .append(", file write ").append(this.failWrite)
                .append(", large still session refused ").append(this.failLargeSession)
                .append(", no picture in six seconds ").append(this.failLargeTimeout)
                .append(", photo mode never came back ").append(this.failNotReady)
                .append(", silent retries that then worked ").append(this.retriesAfterFailure)
                .append(", last stage ").append(this.lastFailStage).append("\n");
        sb.append("END OF ANSWERS\n");
        sb.append("Phone: ").append(android.os.Build.MANUFACTURER).append(" ").append(android.os.Build.MODEL).append(", Android ").append(android.os.Build.VERSION.RELEASE).append(" (SDK ").append(android.os.Build.VERSION.SDK_INT).append(")\n");
        com.instinct.videorecorder.MpFaceMlKit mlkitReport = this.mlkit;
        sb.append("ML Kit detector: ").append(mlkitReport == null ? "not created" : mlkitReport.status)
                .append(mlkitReport == null || mlkitReport.loadMs < 0 ? "" : " in " + mlkitReport.loadMs + " ms")
                .append(", calls ").append(mlkitReport == null ? 0 : mlkitReport.calls)
                .append(", failures ").append(mlkitReport == null ? 0 : mlkitReport.failures)
                .append(", last call ").append(mlkitReport == null ? -1 : mlkitReport.lastMs).append(" ms")
                .append(", in use: ").append(detectorLine()).append("\n");
        sb.append("Light numbers: face box average ").append(this.lastBoxLuma).append(" (this is the one the dark warning uses, on a 0 to 255 scale)")
                .append(", middle of the frame ").append(this.lastCentreLuma)
                .append(", dark warning line: on below ").append(com.instinct.videorecorder.Light.DARK_ON_BELOW).append(" and off above ").append(com.instinct.videorecorder.Light.DARK_OFF_ABOVE)
                .append(", with no face found on below ").append(com.instinct.videorecorder.Light.NO_FACE_DARK_ON_BELOW).append(" and off above ").append(com.instinct.videorecorder.Light.NO_FACE_DARK_OFF_ABOVE)
                .append(", dark warning now ").append(this.darkState ? "on" : "off").append("\n");
        sb.append("Camera in use: id ").append(this.cameraIdStr).append(", ").append(this.facing == 1 ? "front" : "back").append(", sensor turned ").append(this.sensorOrientation).append("\n");
        try {
            android.hardware.camera2.CameraManager cameraManager = (android.hardware.camera2.CameraManager) getSystemService("camera");
            java.lang.StringBuilder sb2 = new java.lang.StringBuilder();
            for (java.lang.String str2 : cameraManager.getCameraIdList()) {
                java.lang.Integer num = (java.lang.Integer) cameraManager.getCameraCharacteristics(str2).get(android.hardware.camera2.CameraCharacteristics.LENS_FACING);
                sb2.append(str2).append("(").append((num == null || num.intValue() != 0) ? "back" : "front").append(", turn ").append((java.lang.Integer) cameraManager.getCameraCharacteristics(str2).get(android.hardware.camera2.CameraCharacteristics.SENSOR_ORIENTATION)).append(") ");
            }
            sb.append("All camera ids: ").append((java.lang.CharSequence) sb2).append("\n");
        } catch (java.lang.Throwable th2) {
            sb.append("All camera ids: unavailable\n");
        }
        sb.append("Detector picture size: ").append(this.previewWidth).append("x").append(this.previewHeight).append("\n");
        android.media.CamcorderProfile pickProfile = pickProfile();
        if (this.recording && this.currentFile != null) {
            sb.append("Recording now: ").append(secs(ageMs(uptimeMillis, this.recStartedAt))).append(" s so far, file ").append(java.lang.Math.round(this.currentFile.length() / 104857.6d) / 10.0d).append(" MB, ").append(this.paused ? "paused" : "running").append("\n");
        } else {
            sb.append("Recording setting, not recording now: ");
        }
        sb.append("  ").append(pickProfile.videoFrameWidth).append("x").append(pickProfile.videoFrameHeight).append(" at ").append(pickProfile.videoFrameRate).append(" fps, ").append(pickProfile.videoBitRate / 1000).append(" kbps, quality setting ").append(qualityName(this.qualitySel)).append(", sound ").append(this.soundBox.isChecked() ? "on" : "off").append("\n");
        long freeNow = freeBytesAnywhere();
        sb.append("Free space now: ").append(sizeWords(freeNow)).append(freeNow < 0 ? " (no path would answer)" : " from " + this.freeSpaceSource).append("\n");
        sb.append("Free space needed for a five minute take plus the copy on Save: ").append(sizeWords(neededBytes(pickProfile))).append("\n");
        if (this.startFreeWanted < 0L) {
            sb.append("Free space at the last recording start: no recording has been started since the app opened\n");
        } else if (this.startFreeBytes < 0L) {
            sb.append("Free space at the last recording start: could not be read, so recording was allowed\n");
        } else {
            sb.append("Free space at the last recording start: ").append(sizeWords(this.startFreeBytes)).append(" from ").append(this.startFreeSource).append(", wanted ").append(sizeWords(this.startFreeWanted)).append("\n");
        }
        if (this.lastTakeMs >= 0) {
            sb.append("Last take: file ").append(this.lastTakeMs / 1000L).append(".").append((this.lastTakeMs % 1000L) / 100L).append(" s, wall clock ").append(this.lastWallMs / 1000L).append(" s, ");
            if (this.lastDropMs >= 1500) {
                sb.append("about ").append(java.lang.Math.round((this.lastDropMs / 1000.0d) * 30.0d)).append(" frames missing, the encoder fell behind").append("\n");
            } else {
                sb.append("no frames missing").append("\n");
            }
            sb.append("Last take playable: ").append(this.lastTakePlayable ? "yes" : "no, it was kept for this report and Save was not offered").append("\n");
        }
        int i = 0;
        for (long j : this.frameTimes) {
            if (j > 0 && uptimeMillis - j <= 3000) {
                i++;
            }
        }
        sb.append("Analysis rate: ").append(rateWords(rateOver(this.analyseTimes, this.analyseIdx, uptimeMillis))).append(" started a second, ")
                .append(rateWords(rateOver(this.finishTimes, this.finishIdx, uptimeMillis))).append(" finished a second, camera delivering ")
                .append(rateWords(rateOver(this.frameTimes, this.frameTimeIdx, uptimeMillis))).append(" a second")
                .append(", dropped because the last analysis was still running ").append(this.busyDrops).append(" times")
                .append(", dropped by the rate limit ").append(this.gapDrops).append(" times, the loop was allowed to start one every ").append(this.lastMinGapMs).append(" ms at that moment, 60 ms while a face is tracked")
                .append(", average wait before an analysis started ").append(this.taskCount <= 0 ? "unknown" : (this.queueWaitSum / this.taskCount) + " ms")
                .append(", average time on the analysis thread ").append(this.taskCount <= 0 ? "unknown" : (this.taskSum / this.taskCount) + " ms")
                .append(", longest gap between starts ").append(this.longestGapMs).append(" ms")
                .append(", and the camera frame that started it arrived ").append(this.worstGapCameraMs < 0L ? "unknown" : this.worstGapCameraMs + " ms after the one before it").append("\n");
        sb.append("Frame budget: whole frame ").append(this.lastRestMs >= 0 ? this.lastRestMs + " ms on the last one" : "unknown")
                .append(", ").append(this.analyseAverage() < 0 ? "unknown" : this.analyseAverage() + " ms average")
                .append(", brightness and detector ").append(this.lastDetBlockMs < 0 ? "unknown" : this.lastDetBlockMs + " ms")
                .append(", landmarker ").append(this.lastMeshBlockMs < 0 ? "unknown" : this.lastMeshBlockMs + " ms on the frames it runs")
                .append(", light check handed to its own thread in ").append(this.lastSegBlockMs < 0 ? "unknown" : this.lastSegBlockMs + " ms")
                .append(", worst so far: brightness and detector ").append(this.worstDetBlockMs).append(" ms, landmarker ").append(this.worstMeshBlockMs).append(" ms, guidance and tracking ").append(this.worstRestMs).append(" ms")
                .append(", frames counted ").append(this.framesCounted).append(" of which over 100 ms ").append(this.framesOver100).append(", over 200 ms ").append(this.framesOver200).append(", over 400 ms ").append(this.framesOver400)
                .append(", fallback detector used ").append(this.haarRuns).append(" times")
                .append(", advanced detector left out of ").append(this.detSkips).append(" frames")
                .append(", light check last call ").append(this.segMs).append(" ms")
                .append(", light checks skipped because one was still running ").append(this.segSkippedBusy)
                .append(", camera ").append(this.previewWidth).append(" by ").append(this.previewHeight).append("\n");
        sb.append("Allocation by stage, over ").append(this.allocFrames).append(" analysed frames: brightness and detector ").append(this.allocFrames <= 0 ? "unknown" : kb(this.allocDetSum / this.allocFrames)).append(", landmarker ").append(this.allocFrames <= 0 ? "unknown" : kb(this.allocMeshSum / this.allocFrames)).append(", light check handoff ").append(this.allocFrames <= 0 ? "unknown" : kb(this.allocSegSum / this.allocFrames)).append(", guidance and everything else ").append(this.allocFrames <= 0 ? "unknown" : kb(this.allocRestSum / this.allocFrames)).append(" per analysed frame. The counter is for the whole app, so work on the other threads lands in the last figure\n");
        sb.append("Garbage collection since the app started: ").append(gcStat("art.gc.gc-count")).append(" collections taking ").append(gcStat("art.gc.gc-time")).append(" ms in total, of which blocking ").append(gcStat("art.gc.blocking-gc-count")).append(" taking ").append(gcStat("art.gc.blocking-gc-time")).append(" ms, bytes allocated ").append(gcStat("art.gc.bytes-allocated")).append("\n");
        sb.append("Camera: ").append(java.lang.Math.round((i / 3.0d) * 10.0d) / 10.0d).append(" frames a second now, ").append(this.framesTotal).append(" since the camera opened, last frame ").append(this.lastFrameMs == 0 ? "never" : ageMs(uptimeMillis, this.lastFrameMs) + " ms ago").append("\n");
        java.lang.String str3 = "yes";
        sb.append("Dark warning: ").append(this.darkState ? "on" : "off").append(", rotation locked: ").append(this.rotLocked ? "yes" : "no").append("\n");
        int savedFront = this.prefs.getInt("rot_front", -1);
        int savedBack = this.prefs.getInt("rot_back", -1);
        sb.append("Rotation: chosen ").append(this.previewRotation).append(", last used ").append(this.lastRotUsed).append(", saved front ").append(savedFront < 0 ? "not saved yet" : java.lang.String.valueOf(savedFront)).append(", saved back ").append(savedBack < 0 ? "not saved yet" : java.lang.String.valueOf(savedBack)).append("\n");
        com.instinct.videorecorder.MainActivity.Snap snap = this.snap;
        java.lang.StringBuilder append = sb.append("Search: ");
        if (snap == null) {
            str = "none yet";
        } else if (snap.searchMode == 1) {
            str = "quick (near last face size)";
        } else {
            str = snap.searchMode == 2 ? "medium" : snap.searchMode == 3 ? "waiting for the next full sweep" : "full";
        }
        append.append(str).append(", face box ").append(this.lastFacePxW).append(" px wide, ");
        if (this.lastFaceAt == 0) {
            append.append("no face seen yet");
        } else {
            long faceAge = ageMs(uptimeMillis, this.lastFaceAt);
            append.append("face seen ").append(secs(faceAge)).append(" s ago");
            if (faceAge > 150 && this.tracker.isLocked()) {
                append.append(" (no fresh detection, tracker holding the last position)");
            }
        }
        append.append("\n");
        sb.append("Stability: guidance changed ").append(guideChangesLast10s()).append(" times in the last 10 seconds, tracked box moved ").append(java.lang.Math.round(this.lastMovePx)).append(" px since the last frame, ").append(java.lang.Math.round(averageMove(uptimeMillis))).append(" px average over the last 10 seconds, tracker locked: ").append(this.tracker.isLocked() ? "yes" : "no").append(", face switches ").append(this.tracker.switches()).append(" since the camera opened").append(", held this face for ").append(this.tracker.lockedForMs(uptimeMillis) < 0 ? "no face yet" : secs(this.tracker.lockedForMs(uptimeMillis)) + " s").append("\n");
        sb.append("Voice: ").append(voiceLine()).append("\n");
        sb.append("Summary: ").append(this.lastSummary.length() == 0 ? "none said yet" : this.lastSummary).append(", said ").append(this.summaryAt == 0 ? "never" : secs(ageMs(uptimeMillis, this.summaryAt)) + " s ago").append(", distance bucket ").append(this.distState == 1 ? "too far" : this.distState == 2 ? "too close" : "good").append("\n");
        long boxAgeMs = this.lastBoxAt == 0 ? -1L : ageMs(uptimeMillis, this.lastBoxAt);
        boolean liveBoxNow = boxAgeMs >= 0 && boxAgeMs <= 400;
        java.lang.String boxWhere = "x " + java.lang.Math.round(this.lastBoxX * 100.0d) / 100.0d + " y " + java.lang.Math.round(this.lastBoxY * 100.0d) / 100.0d + " w " + java.lang.Math.round(this.lastBoxW * 100.0d) / 100.0d + " h " + java.lang.Math.round(this.lastBoxH * 100.0d) / 100.0d + " of the frame, " + this.lastBoxPxW + " by " + this.lastBoxPxH + " px";
        java.lang.String boxReport;
        if (this.lastBoxAt == 0) {
            boxReport = "none, no face box has been seen yet";
        } else if (liveBoxNow) {
            boxReport = "frame #" + this.lastBoxFrameNo + ", " + boxWhere + ", fresh this frame, source the tracker fed by the face detector";
        } else {
            boxReport = "no live face box now, so this verdict is not a position at all; the last box was frame #" + this.lastBoxFrameNo + ", " + boxWhere + ", seen " + secs(boxAgeMs) + " s ago, and the offsets below come from that box";
        }
        sb.append("Analysis frame the offsets are measured on: ").append(this.analysisW).append(" wide by ").append(this.analysisH).append(" tall, target line at ")
                .append(java.lang.Math.round(0.5d * this.analysisW)).append(" px across and ").append(java.lang.Math.round(com.instinct.videorecorder.Guide.TARGET_Y * this.analysisH)).append(" px down; preview surface is ")
                .append(this.previewWidth).append("x").append(this.previewHeight).append("\n");
        java.lang.StringBuilder trace = new java.lang.StringBuilder();
        int tn = this.traceN;
        int shown = tn < 10 ? tn : 10;
        for (int tk = 0; tk < shown; tk++) {
            int slot = (tn - 1 - tk) % 10;
            if (slot < 0) {
                slot = slot + 10;
            }
            if (tk > 0) {
                trace.append(' ');
            }
            trace.append('#').append(this.traceNo[slot]).append(':').append(this.traceCy[slot]).append('%');
            if (this.traceTag[slot] != null) {
                trace.append(" [").append(this.traceTag[slot]).append(']');
            }
        }
        sb.append("Raw boxes the detector itself returned on frame #").append(this.lastDetsFrameNo).append(", before the tracker touched them: ").append(this.lastDetsReport)
                .append("; the tracker's box on the newest frame that had one: frame #").append(this.lastBoxFrameNo).append(", ").append(this.lastBoxPxW).append(" by ").append(this.lastBoxPxH).append(" px\n");
        sb.append("Tone and words on the same frame: the tone sounded on ").append(this.toneOnFrames).append(" frames, and on ").append(this.toneWordMismatch).append(" of those the words for that same frame did not say centred; the tone was stopped for lack of any camera frame ").append(this.toneStallCount).append(" times, ").append(this.toneStallMs).append(" ms in all, longest ").append(this.toneStallLongestMs).append(" ms\n");
        sb.append("Vertical centre of the tracked box, newest first, as frame number then per cent down the frame: ").append(shown == 0 ? "no frame analysed yet" : trace.toString())
                .append("; camera opened or reconfigured ").append(this.reconfigCount).append(" times, last one ").append(this.lastReconfigAt == 0 ? "never" : secs(ageMs(uptimeMillis, this.lastReconfigAt)) + " s ago")
                .append(", ").append(this.framesSinceReconfig).append(" frames analysed since that restart out of ").append(this.frameNo).append(" in all\n");
        sb.append("Centre: inside tolerance ").append(this.centredNow ? "yes" : "no")
                .append(" (tolerance across plus or minus ").append(java.lang.Math.round(com.instinct.videorecorder.Guide.DEAD_X * 1000.0d) / 10.0d).append(" per cent of the width, ")
                .append(java.lang.Math.round(com.instinct.videorecorder.Guide.DEAD_X * (this.previewWidth > 0 ? this.previewWidth : 640))).append(" px on a ").append(this.previewWidth > 0 ? this.previewWidth : 640).append(" px wide frame, and down plus or minus ")
                .append(java.lang.Math.round(com.instinct.videorecorder.Guide.DEAD_Y * 1000.0d) / 10.0d).append(" per cent, size ignored)")
                .append(", raw guidance key ").append(this.lastVerdictKey.length() == 0 ? "none yet" : "\"" + this.lastVerdictKey + "\"")
                .append(", face box from the most recent analysed frame ").append(boxReport)
                .append(" (in pixels: ").append(java.lang.Math.round(this.lastBoxX * this.analysisW)).append(", ").append(java.lang.Math.round(this.lastBoxY * this.analysisH))
                .append(" size ").append(java.lang.Math.round(this.lastBoxW * this.analysisW)).append(" by ").append(java.lang.Math.round(this.lastBoxH * this.analysisH)).append(")")
                .append(", across offset ").append(java.lang.Math.round(this.lastOffsetX * 100.0d)).append("% (")
                .append(java.lang.Math.round(this.lastOffsetPxX)).append(" px) from the middle")
                .append(", down offset ").append(java.lang.Math.round(this.lastOffsetY * 100.0d)).append("% (")
                .append(java.lang.Math.round(this.lastOffsetPxY)).append(" px) from the target line")
                .append(", state now ").append(com.instinct.videorecorder.Talk.stateWords(this.lastVerdictKey))
                .append(", state last spoken ").append(com.instinct.videorecorder.Talk.stateWords(this.spokenKey))
                .append(", entered centre ").append(this.centredEntries).append(" times")
                .append(", announced ").append(this.centredAnnounced).append(" times")
                .append(", tone played ").append(this.centredTones).append(" times")
                .append(", off-centre cue sounded ").append(this.offCueBlips).append(" times in ").append(this.offCueSpells).append(" spells")
                .append(", dips into centre ignored ").append(this.centredDips - this.centredEntries).append(" times")
                .append(", centre cue running: ").append(this.cueGate.running() ? "yes" : "no")
                .append(", centred is the steady tone and off centre is the low blip every 900 ms, both from the same decision on the same frame with no hold, and neither sounds without a live face box; the spoken line goes out through ")
                .append(this.ttsReady ? "the app's own speech engine" : "TalkBack, which queues it out of our sight")
                .append(", so a spoken line can run behind the tone").append("\n");
        com.instinct.videorecorder.MpFaceMesh.Mesh meshReport = this.lastMesh;
        com.instinct.videorecorder.MpFaceMesh meshObject = this.mesh;
        java.lang.StringBuilder head = sb.append("Head: ");
        if (meshObject == null) {
            head.append("landmarker still loading");
        } else if (!meshObject.ready || this.meshBroken) {
            head.append("landmarker ").append(this.meshBroken ? "stopped working" : meshObject.status);
        } else if (meshReport == null) {
            head.append("landmarker ready, has not run yet, it runs on every third analysed frame");
        } else if (!meshReport.found) {
            head.append("landmarker ready, the frame it looked at ").append(secs(ageMs(uptimeMillis, this.meshAt))).append(" s ago had no face in it (it runs on every third analysed frame, so this is not the frame the detector just used)");
        } else {
            head.append("landmarker ready, looked ").append(secs(ageMs(uptimeMillis, this.meshAt))).append(" s ago, turned ").append(java.lang.Math.round(meshReport.yawDeg)).append(" deg (plus means turned to your left)")
                    .append(", tilt ").append(java.lang.Math.round(meshReport.rollDeg)).append(" deg")
                    .append(", chin ratio ").append(java.lang.Math.round(meshReport.pitchRatio * 100.0d) / 100.0d)
                    .append(", eye spacing ").append(java.lang.Math.round(meshReport.eyeDistance * 1000.0d) / 10.0d).append("% of width")
                    .append(", distance about ").append(java.lang.Math.round(meshReport.distanceCm)).append(" cm")
                    .append(", last call ").append(this.meshMs).append(" ms")
                    .append(", average ").append(this.meshAverage() < 0 ? "unknown" : this.meshAverage() + " ms").append(" and worst ").append(this.meshWorst() < 0 ? "unknown" : this.meshWorst() + " ms").append(" over the last ").append(this.meshRecentCount()).append(" calls, every third frame");
        }
        sb.append("\n");
        com.instinct.videorecorder.MpSeg.Reading segReport = this.lastSeg;
        com.instinct.videorecorder.MpSeg segObject = this.seg;
        java.lang.StringBuilder light = sb.append("Light: ");
        if (segObject == null) {
            light.append("segmenter still loading");
        } else if (!segObject.ready || this.segBroken) {
            light.append("segmenter ").append(this.segBroken ? "stopped working" : segObject.status);
        } else if (segReport == null) {
            light.append("segmenter ready, never asked yet, runs ").append(this.segRuns);
        } else if (!segReport.ok) {
            light.append("segmenter ready, no reading after ").append(this.segRuns).append(" runs: ").append(segReport.reason.length() > 0 ? segReport.reason : "reason unknown").append(", ").append(this.segMs).append(" ms");
        } else {
            light.append("person ").append(java.lang.Math.round(segReport.personFraction * 100.0d)).append("% of frame")
                    .append(", face light ").append(segReport.personLuma)
                    .append(", background light ").append(segReport.backgroundLuma)
                    .append(", backlit ").append(segReport.backlit ? "yes" : "no")
                    .append(", last call ").append(this.segMs).append(" ms")
                    .append(", ").append(this.segRuns).append(" runs since the camera opened");
        }
        sb.append("\n");
        int firstFact = java.lang.Math.max(0, this.photoFacts.size() - 3);
        for (int pi = firstFact; pi < this.photoFacts.size(); pi++) {
            sb.append("Photo ").append(pi + 1).append(" of ").append(this.photoFacts.size()).append(": ").append(this.photoFacts.get(pi)).append("\n");
        }
        sb.append("Photo mode: ").append(this.photoMode ? "on" : "off").append(", auto ").append(this.autoPhoto ? "on" : "off").append(", still size ").append(this.photoSize == null ? "none" : this.photoSize.getWidth() + "x" + this.photoSize.getHeight()).append(", photos taken ").append(this.photosTaken).append(", failed ").append(this.photosFailed).append(", last ").append(this.lastPhotoName == null ? "none" : this.lastPhotoName).append("\n");
        sb.append("Earphones: ").append(headphonesOn() ? this.earphoneType + ", so during a take both tones play into them and the microphone stays clean" : "none connected, so during a take neither tone plays and the short centred chime is used instead").append(this.headphonesSeen ? ", earphones have been seen this session" : "").append("\n");
        sb.append("Small drifts kept quiet: ").append(this.quietSkips).append(" times, the tone and the vibration still fired\n");
        sb.append("Centre crop pass: ").append(this.cropPassRuns).append(" runs, ").append(this.cropPassHits).append(" found a face, runs only when the first look finds nothing, at most every third frame, and only above 5.5 analyses a second").append("\n");
        sb.append("Pose: ")
                .append(this.poseUsingMatrix ? "using the landmarker's 3D matrix angles, they agreed with the landmarks" : "using the landmark angles, the matrix has not agreed yet or disagreed")
                .append(", matrix yaw ").append(java.lang.Math.round(this.matrixYawDeg)).append(" deg against landmark yaw ").append(java.lang.Math.round(this.landmarkYawDeg)).append(" deg")
                .append(", matrix roll ").append(java.lang.Math.round(this.matrixRollDeg)).append(" deg against landmark roll ").append(java.lang.Math.round(this.landmarkRollDeg)).append(" deg")
                .append(", matrix pitch ").append(java.lang.Math.round(this.matrixPitchDeg)).append(" deg (not used for any spoken line yet)")
                .append(", matrix distance ").append(java.lang.Math.round(this.matrixDistanceCm)).append(" cm against eye spacing ").append(java.lang.Math.round(this.landmarkDistanceCm)).append(" cm")
                .append(", distance in use: ").append(this.distanceCheck.using() ? "the landmarker's own" : "the eye spacing")
                .append(", matrix readings seen ").append(this.matrixPoseSeen)
                .append(", checks passed ").append(this.distanceCheck.good()).append(" of ").append(this.distanceCheck.seen()).append("\n");
        sb.append("Detector: ").append(detectorLine()).append(", ran ").append(this.detRuns).append(" times, left out of ").append(this.detSkips).append(" frames because the face was already being followed, detector pass ").append(this.lastAnalyseMs >= 0 ? this.lastAnalyseMs + " ms" : "unknown").append(", full analysis ").append(this.analyseAverage() < 0 ? "unknown" : this.analyseAverage() + " ms average").append(", ").append(java.lang.Math.round(analyseRate(uptimeMillis) * 10.0d) / 10.0d).append(" analyses a second").append("\n");
        if (snap != null) {
            sb.append("Last analysed frame: ").append(this.lastVerdictAt == 0 ? "none yet" : secs(ageMs(uptimeMillis, this.lastVerdictAt)) + " s ago").append(", brightness ").append(snap.luma).append(", faces ").append(snap.boxes);
            if (snap.boxes > 0) {
                sb.append(", biggest ").append(java.lang.Math.round(snap.w * 100.0d)).append("% wide at ").append(java.lang.Math.round(snap.cx * 100.0d)).append("% across, ").append(java.lang.Math.round(snap.cy * 100.0d)).append("% down");
            }
            sb.append(", that frame said: ").append(snap.text);
        } else {
            sb.append("Last analysed frame: none yet");
        }
        sb.append("\n");
        java.lang.StringBuilder append2 = sb.append("State: camera ").append(this.cameraOpen ? "open" : "closed").append(", session ").append(this.sessionReady ? "ready" : "not ready").append(", recording ");
        if (!this.recording) {
            str3 = "no";
        } else if (this.paused) {
            str3 = "paused";
        }
        append2.append(str3).append("\n");
        sb.append("Guidance for the current state: ").append(this.lastVerdictText != null ? this.lastVerdictText : "none").append("\n");
        boolean vibrateSaved = true;
        try {
            vibrateSaved = this.prefs.getBoolean("vibrate", true);
        } catch (java.lang.Throwable th0) {
        }
        sb.append("Vibration: ").append(this.vibrateOn ? "on" : "off").append(this.vibrator == null || !this.vibrator.hasVibrator() ? ", no vibrator on this phone" : "").append(", saved on disk: ").append(vibrateSaved ? "on" : "off").append(", check box: ").append(this.vibrateBox != null && this.vibrateBox.isChecked() ? "on" : "off").append("\n");
        sb.append("Faces in frame: ").append(this.faceCountNow).append(this.faceCountNow == 1 ? " (one face, the ordinary guidance applies)" : this.faceCountNow == 0 ? " (no face)" : " (the count is said when it changes)").append(this.faceCountSpokeAt == 0 ? "" : ", count last said " + secs(ageMs(uptimeMillis, this.faceCountSpokeAt)) + " s ago").append("\n");
        {
            sb.append("Saved spot: none saved yet\n");
        }
        sb.append("Recent events:\n");
        java.util.Iterator<java.lang.String> it = this.eventLog.iterator();
        while (it.hasNext()) {
            sb.append("  ").append(it.next()).append("\n");
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /** The uncapped report, for when the short one is not enough. Shared in parts if it is huge. */
    /**
     * The full report goes as a plain text FILE, never as an image and never truncated.
     *
     * He is blind, so the file is for whoever reads it for him, and a text file carries every
     * number exactly. The old version put the whole report in the share text, which the receiving
     * app cut off part way, so it is written to a file and shared as that file.
     */
    public void shareFullReport() {
        // Ask the phone first, so the report itself carries the list of apps it saw at this moment.
        discoverShareTargets();
        java.lang.String str;
        try {
            str = buildReport();
        } catch (java.lang.Throwable th) {
            str = "The report could not be built: " + th;
        }
        java.io.File file = null;
        try {
            java.io.File dir = getExternalFilesDir(android.os.Environment.DIRECTORY_DOCUMENTS);
            if (dir == null) {
                dir = new java.io.File(getFilesDir(), "reports");
            }
            dir.mkdirs();
            java.lang.String stamp = new java.text.SimpleDateFormat("d MMM h-mm a", java.util.Locale.US).format(new java.util.Date());
            file = new java.io.File(dir, "Recorder report " + stamp + ".txt");
            java.io.FileOutputStream out = new java.io.FileOutputStream(file);
            out.write(str.getBytes("UTF-8"));
            out.flush();
            out.close();
            this.reportFile = file;
            logEvent("full report written to " + file.getAbsolutePath() + ", " + str.length() + " characters");
        } catch (java.lang.Throwable thFile) {
            android.util.Log.w(TAG, "report file failed", thFile);
            file = null;
        }
        if (file == null) {
            say(com.instinct.videorecorder.Lang.tr("The report file could not be written, so the report is going as text instead."));
        }
        chooseReportDestination(file, str);
    }

    /**
     * Asks his phone which installed apps will take a text share, so nothing is assumed.
     *
     * Android 11 and later hide other apps from this question unless the manifest asks for it, so
     * the manifest carries an intent query for ACTION_SEND text/plain. No permission is involved.
     */
    private void discoverShareTargets() {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        java.util.ArrayList<java.lang.String> pkgs = new java.util.ArrayList<java.lang.String>();
        try {
            android.content.Intent probe = new android.content.Intent("android.intent.action.SEND");
            probe.setType("text/plain");
            java.util.List<android.content.pm.ResolveInfo> list = getPackageManager().queryIntentActivities(probe, 0);
            for (int i = 0; i < list.size(); i++) {
                android.content.pm.ResolveInfo ri = list.get(i);
                java.lang.String pkg = ri.activityInfo == null ? "" : ri.activityInfo.packageName;
                java.lang.String label = "";
                try {
                    label = java.lang.String.valueOf(ri.loadLabel(getPackageManager()));
                } catch (java.lang.Throwable thLabel) {
                    label = "?";
                }
                pkgs.add(pkg);
                if (sb.length() > 0) {
                    sb.append("; ");
                }
                sb.append(label).append(" (").append(pkg).append(")");
            }
            if (sb.length() == 0) {
                sb.append("none, the phone listed no app that takes a text share");
            }
        } catch (java.lang.Throwable th) {
            sb.append("could not ask the phone: ").append(th);
        }
        this.shareTargetPkgs = pkgs;
        this.shareTargetsReport = sb.toString();
        logEvent("share targets for a text report: " + sb);
    }

    /** One report, then one choice, and only between the apps that are actually there. */
    private void chooseReportDestination(final java.io.File file, final java.lang.String text) {
        boolean telegram = false;
        boolean instinct = false;
        java.util.List<java.lang.String> pkgs = this.shareTargetPkgs;
        for (int i = 0; i < pkgs.size(); i++) {
            java.lang.String p = pkgs.get(i);
            if ("org.telegram.messenger".equals(p)) {
                telegram = true;
            } else if ("co.instinct.mobile".equals(p)) {
                instinct = true;
            }
        }
        if (telegram && instinct) {
            askReportDestination(file, text);
        } else if (instinct) {
            sendReportTo(file, text, "co.instinct.mobile");
        } else if (telegram) {
            sendReportTo(file, text, "org.telegram.messenger");
        } else if (file != null) {
            shareFile(file, "text/plain", "Send the full diagnostic report");
        } else {
            shareReportText(text);
        }
    }

    /**
     * The choice, by ear. TalkBack reads the dialog and every button itself, so the app says
     * nothing while TalkBack is on; the app speaks the question only when it is the only voice.
     */
    private void askReportDestination(final java.io.File file, final java.lang.String text) {
        if (!this.touchExploration) {
            say(com.instinct.videorecorder.Lang.tr("The full report is ready. Where should it go? Telegram or Instinct."));
        }
        this.ui.post(new java.lang.Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                try {
                    android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(com.instinct.videorecorder.MainActivity.this);
                    b.setTitle(com.instinct.videorecorder.Lang.tr("Send the full report"));
                    b.setPositiveButton(com.instinct.videorecorder.Lang.tr("Telegram"), new android.content.DialogInterface.OnClickListener() {
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(android.content.DialogInterface d, int which) {
                            com.instinct.videorecorder.MainActivity.this.sendReportTo(file, text, "org.telegram.messenger");
                        }
                    });
                    b.setNegativeButton(com.instinct.videorecorder.Lang.tr("Instinct"), new android.content.DialogInterface.OnClickListener() {
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(android.content.DialogInterface d, int which) {
                            com.instinct.videorecorder.MainActivity.this.sendReportTo(file, text, "co.instinct.mobile");
                        }
                    });
                    b.setNeutralButton(com.instinct.videorecorder.Lang.tr("Cancel"), null);
                    b.show();
                } catch (java.lang.Throwable th) {
                    logEvent("the report choice could not be shown, going to Telegram: " + th);
                    sendReportTo(file, text, "org.telegram.messenger");
                }
            }
        });
    }

    /** Hands the report file to one named app, and says which one out loud. */
    private void sendReportTo(final java.io.File file, final java.lang.String text, final java.lang.String pkg) {
        android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.SUBJECT", "Video recorder full diagnostic report");
        boolean attached = false;
        if (file != null) {
            try {
                intent.putExtra("android.intent.extra.STREAM", com.instinct.videorecorder.ShareProvider.uriFor(file, "text/plain"));
                intent.addFlags(1);
                attached = true;
            } catch (java.lang.Throwable thUri) {
                logEvent("the report file could not be attached, sending the text instead: " + thUri);
            }
        }
        if (!attached) {
            intent.putExtra("android.intent.extra.TEXT", text);
        }
        intent.setPackage(pkg);
        intent.addFlags(268435456);
        try {
            startActivity(intent);
            this.quietUntil = android.os.SystemClock.uptimeMillis() + 20000;
            if ("co.instinct.mobile".equals(pkg)) {
                this.instinctShares++;
                logEvent("the full report went to Instinct");
                say(com.instinct.videorecorder.Lang.tr("The full report is going to Instinct."));
            } else {
                this.telegramShares++;
                logEvent("the full report went to Telegram");
                say(com.instinct.videorecorder.Lang.tr("The full report is going to Telegram. Press send."));
            }
        } catch (java.lang.Throwable th) {
            logEvent("the report could not be handed to " + pkg + ": " + th);
            if ("co.instinct.mobile".equals(pkg)) {
                say(com.instinct.videorecorder.Lang.tr("Instinct could not take the report, so it is going to Telegram."));
                sendReportTo(file, text, "org.telegram.messenger");
            } else if (file != null) {
                shareFile(file, "text/plain", "Send the full diagnostic report");
            } else {
                shareReportText(text);
            }
        }
    }

    /** The system chooser with the report as text, for when nothing else can take it. */
    private void shareReportText(java.lang.String text) {
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
            intent.setType("text/plain");
            intent.putExtra("android.intent.extra.SUBJECT", "Video recorder full diagnostic report");
            intent.putExtra("android.intent.extra.TEXT", text);
            startActivity(android.content.Intent.createChooser(intent, "Send full diagnostic report"));
            this.quietUntil = android.os.SystemClock.uptimeMillis() + 20000;
            say(com.instinct.videorecorder.Lang.tr("Choose where to share it."));
        } catch (java.lang.Throwable th) {
            say(com.instinct.videorecorder.Lang.tr("The share sheet could not open."));
        }
    }

    public void shareReport() {
        java.lang.String str;
        try {
            str = buildReport();
            // The route to him caps a message at 4096 characters, and both reports we received
            // stopped dead at exactly that. The answers are at the top now, so a cut costs detail.
            // Cutting here, on a line boundary, means nothing is lost silently mid-sentence.
            if (str.length() > 4000) {
                int cut = str.lastIndexOf('\n', 3900);
                if (cut < 2000) {
                    cut = 3900;
                }
                str = str.substring(0, cut) + "\nReport shortened to fit the message limit. Press Send full diagnostic report for the rest.\n";
            }
        } catch (java.lang.Throwable th) {
            str = "The report could not be built: " + th;
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
            intent.setType("text/plain");
            intent.putExtra("android.intent.extra.SUBJECT", "Video recorder diagnostic report");
            intent.putExtra("android.intent.extra.TEXT", str);
            if (!shareToTelegram(intent)) {
                startActivity(android.content.Intent.createChooser(intent, "Send diagnostic report"));
            }
            this.quietUntil = android.os.SystemClock.uptimeMillis() + 20000;
            say(com.instinct.videorecorder.Lang.tr("Report ready in Telegram. Press send."));
        } catch (java.lang.Throwable th2) {
            android.util.Log.w(TAG, "share report failed", th2);
            say(com.instinct.videorecorder.Lang.tr("The share sheet could not open."));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:14:0x0067 A[Catch: all -> 0x00ea, TryCatch #0 {all -> 0x00ea, blocks: (B:3:0x0009, B:6:0x0017, B:8:0x0026, B:11:0x002e, B:12:0x005d, B:14:0x0067, B:15:0x006c, B:17:0x0077, B:19:0x007b, B:20:0x00c7, B:23:0x00d0, B:25:0x00dd, B:26:0x00e2, B:33:0x00c2, B:34:0x006a, B:35:0x0058), top: B:2:0x0009 }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x00cb  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00dd A[Catch: all -> 0x00ea, TryCatch #0 {all -> 0x00ea, blocks: (B:3:0x0009, B:6:0x0017, B:8:0x0026, B:11:0x002e, B:12:0x005d, B:14:0x0067, B:15:0x006c, B:17:0x0077, B:19:0x007b, B:20:0x00c7, B:23:0x00d0, B:25:0x00dd, B:26:0x00e2, B:33:0x00c2, B:34:0x006a, B:35:0x0058), top: B:2:0x0009 }] */
    /* JADX WARN: Removed duplicated region for block: B:31:0x00e0  */
    /* JADX WARN: Removed duplicated region for block: B:32:0x00ce  */
    /* JADX WARN: Removed duplicated region for block: B:34:0x006a A[Catch: all -> 0x00ea, TryCatch #0 {all -> 0x00ea, blocks: (B:3:0x0009, B:6:0x0017, B:8:0x0026, B:11:0x002e, B:12:0x005d, B:14:0x0067, B:15:0x006c, B:17:0x0077, B:19:0x007b, B:20:0x00c7, B:23:0x00d0, B:25:0x00dd, B:26:0x00e2, B:33:0x00c2, B:34:0x006a, B:35:0x0058), top: B:2:0x0009 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    /**
     * Runs the light check on its own thread.
     *
     * The light check reads how much of the frame is him and how bright he is against the
     * background, which changes over seconds, not frames. Making the framing loop wait for it
     * held the whole analysis back: the loop is what keeps the guidance and the tone up to his
     * movement, so it must never queue behind the light. It runs on its own thread now, on the
     * same frames as before, and a frame is skipped only if the previous check has not finished.
     */
    void segRun(com.instinct.videorecorder.MpSeg model, int[] gray, int width, int height) {
        try {
            this.segRuns++;
            com.instinct.videorecorder.MpSeg.Reading reading = model.measure(gray, width, height);
            if (reading != null) {
                this.lastSeg = reading;
                this.segMs = (int) model.lastMs;
            }
        } catch (java.lang.Throwable th) {
            this.segBroken = true;
            this.logEvent("selfie segmenter failed: " + th);
            android.util.Log.w(TAG, "selfie segmenter failed", th);
        } finally {
            this.segBusy = false;
        }
    }

    /** Called on the analysis thread as a frame's work starts, so the wait before it can be seen. */
    long noteTaskStart(long submittedAt) {
        long startedAt = android.os.SystemClock.uptimeMillis();
        android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_DISPLAY);
        this.queueWaitSum += startedAt - submittedAt;
        this.taskCount++;
        return startedAt;
    }

    /** Called when a frame's work is done: the time it took, and it frees the pipeline. */
    void noteTaskEnd(long startedAt) {
        long endedAt = android.os.SystemClock.uptimeMillis();
        this.taskSum += endedAt - startedAt;
        synchronized (this.finishTimes) {
            this.finishTimes[this.finishIdx % this.finishTimes.length] = endedAt;
            this.finishIdx++;
        }
        this.detectBusy = false;
    }

    private static java.lang.String gcStat(java.lang.String key) {
        try {
            java.lang.String value = android.os.Debug.getRuntimeStat(key);
            return value == null ? "unknown" : value;
        } catch (java.lang.Throwable th) {
            return "unknown";
        }
    }

    private static java.lang.String rateWords(int inThreeSeconds) {
        return java.lang.String.valueOf(java.lang.Math.round((inThreeSeconds / 3.0d) * 10.0d) / 10.0d);
    }

    /** How many entries of a ring of timestamps fall inside the last three seconds. */
    private static int rateOver(long[] ring, int idx, long now) {
        int n = java.lang.Math.min(idx, ring.length);
        int count = 0;
        for (int i = 0; i < n; i++) {
            if (ring[i] > 0L && now - ring[i] <= 3000L) {
                count++;
            }
        }
        return count;
    }

    /** Analyses per second over the last three seconds. */
    private double analyseRate(long now) {
        synchronized (this.analyseTimes) {
            int n = java.lang.Math.min(this.analyseIdx, this.analyseTimes.length);
            int count = 0;
            for (int i = 0; i < n; i++) {
                if (now - this.analyseTimes[i] <= 3000L) {
                    count++;
                }
            }
            return count / 3.0d;
        }
    }

    private long analyseAverage() {
        synchronized (this.analyseRecent) {
            int n = java.lang.Math.min(this.analyseRecentIdx, this.analyseRecent.length);
            if (n <= 0) {
                return -1;
            }
            long sum = 0;
            for (int i = 0; i < n; i++) {
                sum += this.analyseRecent[i];
            }
            return sum / n;
        }
    }

    private static double secs(long ms) {
        return java.lang.Math.round(ms / 100.0d) / 10.0d;
    }

    private int meshRecentCount() {
        synchronized (this.meshRecent) {
            return java.lang.Math.min(this.meshRecentIdx, this.meshRecent.length);
        }
    }

    private long meshAverage() {
        synchronized (this.meshRecent) {
            int n = java.lang.Math.min(this.meshRecentIdx, this.meshRecent.length);
            if (n <= 0) {
                return -1;
            }
            long sum = 0;
            for (int i = 0; i < n; i++) {
                sum += this.meshRecent[i];
            }
            return sum / n;
        }
    }

    private long meshWorst() {
        synchronized (this.meshRecent) {
            int n = java.lang.Math.min(this.meshRecentIdx, this.meshRecent.length);
            long worst = -1;
            for (int i = 0; i < n; i++) {
                if (this.meshRecent[i] > worst) {
                    worst = this.meshRecent[i];
                }
            }
            return worst;
        }
    }

    /** One sentence, said once the frame settles, telling him what the camera sees. */
    private String settleSummary() {
        com.instinct.videorecorder.MpFaceMesh.Mesh m = this.lastMesh;
        com.instinct.videorecorder.MpSeg.Reading seg = this.lastSeg;
        return com.instinct.videorecorder.Talk.summarySentence(this.lastVerdictKey, m != null && m.found, m == null ? 0.0d : m.distanceCm, this.distState, seg != null && seg.ok, seg != null && seg.ok && seg.backlit, this.darkState, this.yawState, this.pitchState, this.rollState);
    }

    /**
     * The camera report, spoken on demand.
     *
     * It used to be put on the shared speech queue, which the guidance flushes with every line
     * and the centred-state change stops outright, so he never heard it. It now stops the voice,
     * speaks the verdict first, then three or four short lines, and holds the guidance's speech
     * for twenty seconds so nothing can cut it. The tones, the shutter and the vibration are
     * untouched; only speech waits.
     */
    public void speakDiagnostics() {
        long now = android.os.SystemClock.uptimeMillis();
        this.diagnosticUntil = now + 22000L;
        try {
            java.lang.String[] lines = diagnosticLines();
            android.speech.tts.TextToSpeech engine = this.tts;
            if (engine != null && this.ttsReady) {
                try {
                    engine.stop();
                } catch (java.lang.Throwable th) {
                }
            }
            int chars = 0;
            this.diagUtterStart = this.utterSeq + 1;
            for (int i = 0; i < lines.length; i++) {
                java.lang.String line = lines[i];
                if (line == null || line.length() == 0) {
                    continue;
                }
                chars += line.length();
                this.utterSeq++;
                java.lang.String id = "vrd" + this.utterSeq;
                this.lastSpeakAt = android.os.SystemClock.uptimeMillis();
                this.lastSpeakChars = line.length();
                this.lastSayAt = this.lastSpeakAt;
                if (engine != null && this.ttsReady) {
                    engine.speak(line, i == 0 ? 0 : 1, null, id);
                } else {
                    this.status.setText(line);
                    this.status.announceForAccessibility(line);
                }
            }
            this.diagChars = chars;
            this.status.setText(lines.length > 0 ? lines[0] : "");
            logEvent("camera report spoken: " + lines.length + " lines, " + chars + " characters, utterance vrd" + this.diagUtterStart + " to vrd" + this.utterSeq + ", voice " + (this.ttsReady ? "app engine" : "TalkBack announcement"));
        } catch (java.lang.Throwable th2) {
            this.status.setText(com.instinct.videorecorder.Lang.tr("The camera report could not be read."));
            this.status.announceForAccessibility(com.instinct.videorecorder.Lang.tr("The camera report could not be read."));
            logEvent("camera report failed: " + th2);
        }
    }

    /** Four short lines, all in his language, the verdict first. */
    private java.lang.String[] diagnosticLines() {
        java.lang.String verdict = this.lastVerdictText == null ? com.instinct.videorecorder.Lang.tr("No face in view.") : this.lastVerdictText;
        boolean framesOk = this.lastFrameMs != 0 && android.os.SystemClock.uptimeMillis() - this.lastFrameMs <= 3000;
        java.lang.String camera = framesOk
                ? com.instinct.videorecorder.Lang.tr("The camera is running.")
                : com.instinct.videorecorder.Lang.tr("The camera is not sending pictures.");
        int faces = this.snap == null ? 0 : this.snap.boxes;
        java.lang.String faceLine = com.instinct.videorecorder.Lang.tr("Faces in view: ") + faces + ".";
        com.instinct.videorecorder.MpFaceMesh.Mesh meshNow = this.lastMesh;
        if (meshNow != null && meshNow.found && meshNow.distanceCm > 0.0d) {
            faceLine = faceLine + " " + com.instinct.videorecorder.Lang.tr("Face distance ") + java.lang.Math.round(meshNow.distanceCm) + com.instinct.videorecorder.Lang.tr(" centimetres.");
        }
        com.instinct.videorecorder.MpSeg.Reading segNow = this.lastSeg;
        java.lang.String lightLine;
        if (segNow == null || !segNow.ok) {
            lightLine = com.instinct.videorecorder.Lang.tr("Brightness ") + this.lastLuma + ".";
        } else {
            lightLine = (segNow.backlit ? com.instinct.videorecorder.Lang.tr("The light is behind you.") : com.instinct.videorecorder.Lang.tr("The light on your face is good.")) + " " + com.instinct.videorecorder.Lang.tr("Brightness ") + this.lastLuma + ".";
        }
        return new java.lang.String[]{verdict, camera, faceLine, lightLine};
    }

    public void guide(java.lang.String str, java.lang.String str2) {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        if (str.equals(this.spokenKey)) {
            this.pendingKey = str;
            this.pendingSince = uptimeMillis;
            return;
        }
        if (!str.equals(this.pendingKey)) {
            this.pendingKey = str;
            this.pendingSince = uptimeMillis;
            return;
        }
        // He asked for the guidance to arrive on the change, not after it: 60 ms is enough to
        // reject a single bad frame and far short of the 150 ms that was here.
        if (uptimeMillis - this.pendingSince < 60) {
            return;
        }
        this.lastGuideAt = uptimeMillis;
        boolean centred = com.instinct.videorecorder.Guide.centred(str);
        boolean wasCentred = com.instinct.videorecorder.Guide.centred(this.spokenKey);
        java.lang.String previousKey = this.spokenKey;
        this.spokenKey = str;
        this.lastGuideText = str2;

        // The tone has already changed on this frame. Anything being said about the old state
        // must stop now, or he hears a voice telling him he is off centre while the centred
        // tone is sounding. This is the single place the two are kept in step.
        boolean positionCentred = com.instinct.videorecorder.Guide.centredPosition(str);
        if (positionCentred != this.lastSpokenCentred) {
            this.lastSpokenCentred = positionCentred;
            if (this.speechBusy(uptimeMillis)) {
                cutSpeechForNewState();
            }
        }

        if (centred) {
            this.lastCentredAt = uptimeMillis;
        }
        // Words wait a quarter of a second; the tone does not. A line that is about to be killed by
        // the next state change is better not started, and a line that only exists because his
        // face is on the boundary is noise. Both are speech-only: the state itself is already
        // updated above, and the tone has already acted on it.
        if (!str.equals(this.heldSpeakKey)) {
            this.heldSpeakKey = str;
            this.heldSpeakAt = uptimeMillis;
            return;
        }
        if (uptimeMillis - this.heldSpeakAt < 250L) {
            return;
        }
        if (nearBoundary()) {
            this.speakHeldAtBoundary++;
            return;
        }
        boolean quiet = com.instinct.videorecorder.QuietDrift.nearCentre(previousKey) && com.instinct.videorecorder.QuietDrift.nearCentre(str);
        if (uptimeMillis < this.diagnosticUntil) {
            // The camera report is speaking. Guidance waits its turn instead of flushing it away.
            quiet = true;
        }
        if (this.touchExploration && uptimeMillis < this.touchQuietUntil) {
            // TalkBack is talking: he is touching or swiping the screen to explore it. The app
            // yields to TalkBack rather than fighting it, and resumes when his fingers stop.
            quiet = true;
        }
        if (this.photoQuiet) {
            // Just after a photo. Silence until he is back in the centre.
            quiet = true;
        }
        if (quiet) {
            this.quietSkips++;
        } else {
            // A line that started less than 1.2 seconds ago is still in the middle of a sentence.
            // The new line queues behind it instead of wiping it out, so he hears every word; the
            // tone has already told him the new state, so the words may lag. A line older than
            // that is close to its end, and flushing it costs him nothing.
            long lineAge = uptimeMillis - this.lastSpeakAt;
            boolean young = this.speechBusy(uptimeMillis) && lineAge < 1200L;
            if (young) {
                this.speechQueuedBehind++;
            } else if (this.speechBusy(uptimeMillis)) {
                this.speechCutOnNewLine++;
            }
            speak(str2, !young);
        }
    }

    /**
     * The status sentence. Said two seconds after the guidance for the current state was
     * spoken, then again whenever the state changes, and every 10 seconds while it does not.
     */
    /**
     * Stops whatever is being said, because the tone has just changed state under it.
     *
     * The spoken line describing the old state is worthless the instant the verdict flips: it
     * either tells him he is off centre while the centred tone sounds, or the reverse. Cutting
     * it means the voice is silent until it has something true to say about the state he is in
     * now.
     */
    private void cutSpeechForNewState() {
        // A state change does not stop the line being spoken, at any age. Losing a word
        // mid-sentence is worse for someone listening only than hearing a sentence about the
        // state he has just left, and he said so: no line may be cut. The next guidance line
        // queues behind whatever is playing, and the centre word still flushes ahead of it.
        //
        // 8.28: this used to count the cut and then do it anyway, so the report said the line
        // was held while the engine was stopped underneath it. The stop is gone. Nothing else
        // about the tone or the words changes.
        this.speechCutsHeldOff++;
    }

    private void maybeSummarise() {
        long now = android.os.SystemClock.uptimeMillis();
        if (now < this.diagnosticUntil || this.photoQuiet) {
            return;
        }
        if (this.touchExploration && now < this.touchQuietUntil) {
            return;
        }
        if (!this.speechBusy(now)) {
            java.lang.String idle = this.takeQueued();
            if (idle != null) {
                speak(idle, false);
                return;
            }
        }
        if (now < this.quietUntil) {
            return;
        }
        // The automatic status is gone. He said it disturbed him for no reason while he was
        // framing a shot, and he wants it only when he presses "What does the camera see?".
        // This method now does one thing only: it lets a queued line out when the voice is free.
        // The button speaks the status itself, through speakDiagnostics.
        this.summaryKey = this.lastVerdictKey;
        this.summaryAt = now;
    }

    private void speak(java.lang.String str, boolean z) {
        if (str == null) {
            return;
        }
        this.status.setText(str);
        this.lastSpeakAt = android.os.SystemClock.uptimeMillis();
        this.lastSpeakChars = str.length();
        this.lastSayAt = this.lastSpeakAt;
        this.utterSeq++;
        java.lang.String str2 = "vr" + this.utterSeq;
        android.speech.tts.TextToSpeech textToSpeech = this.tts;
        if (this.ttsReady && textToSpeech != null) {
            textToSpeech.speak(str, z ? 0 : 1, null, str2);
        } else {
            this.status.announceForAccessibility(str);
        }
    }

    private void onUtteranceStart(java.lang.String str) {
        if (str != null && str.equals("vr" + this.utterSeq)) {
            this.utterStarted++;
        }
    }

    private void onUtteranceEnd(java.lang.String str) {
        if (str == null || !str.equals("vr" + this.utterSeq)) {
            return;
        }
        this.ui.post(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.98
            @Override // java.lang.Runnable
            public void run() {
                com.instinct.videorecorder.MainActivity.this.maybeRepeat();
            }
        });
    }

    private void maybeRepeat() {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        if (uptimeMillis < this.diagnosticUntil || this.photoQuiet) {
            return;
        }
        if (this.touchExploration && uptimeMillis < this.touchQuietUntil) {
            return;
        }
        boolean haveQueued;
        synchronized (this.sayQueue) {
            haveQueued = !this.sayQueue.isEmpty();
        }
        if (haveQueued) {
            if (!this.speechBusy(uptimeMillis)) {
                java.lang.String queued = this.takeQueued();
                if (queued != null) {
                    speak(queued, false);
                }
            }
            return;
        }
        if (!this.cameraOpen || this.inResult || this.lastVerdictText == null) {
            return;
        }
        if (uptimeMillis - this.lastVerdictAt > 1500) {
            return;
        }
        if (this.repeatIndex != 0 && uptimeMillis - this.lastSpeakAt < repeatMs()) {
            return;
        }
        if (uptimeMillis - this.lastSpeakAt < 250) {
            this.ui.postDelayed(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.97
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.maybeRepeat();
                }
            }, 250L);
            return;
        }
        speak(this.lastVerdictText, false);
    }

    private long watchdogMs() {
        return this.repeatIndex == 0 ? 2500L : repeatMs() + 1200L;
    }

    private void noteGuideChange() {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        this.guideChangeTimes.add(java.lang.Long.valueOf(uptimeMillis));
        while (!this.guideChangeTimes.isEmpty() && uptimeMillis - this.guideChangeTimes.get(0).longValue() > 10000) {
            this.guideChangeTimes.remove(0);
        }
    }

    private int guideChangesLast10s() {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        while (!this.guideChangeTimes.isEmpty() && uptimeMillis - this.guideChangeTimes.get(0).longValue() > 10000) {
            this.guideChangeTimes.remove(0);
        }
        return this.guideChangeTimes.size();
    }

    /**
     * Names the detector that actually produced the last frame's boxes first, so the line can
     * never lead with a detector that is merely loaded. It used to lead with MediaPipe whatever
     * was in use, which made the experiment look like a failure when it was not.
     */
    private java.lang.String detectorLine() {
        java.lang.String used;
        if ("ML Kit".equals(this.detectorUsed)) {
            used = "ML Kit bundled";
        } else if ("advanced".equals(this.detectorUsed) || "advanced, following".equals(this.detectorUsed) || "advanced, centre crop".equals(this.detectorUsed)) {
            used = "MediaPipe BlazeFace";
        } else if ("fallback".equals(this.detectorUsed)) {
            used = "Haar fallback";
        } else {
            used = "none yet";
        }
        StringBuilder sb = new StringBuilder(used);
        sb.append(" (last frame ").append(this.detectorUsed).append(")")
                .append(", frames this session: ML Kit ").append(this.mlKitFrames)
                .append(", MediaPipe ").append(this.mpFrames)
                .append(", Haar ").append(this.haarFrames);
        com.instinct.videorecorder.MpFace mpFace = this.mp;
        if (mpFace != null && mpFace.ready) {
            sb.append(", MediaPipe last inference ").append(mpFace.lastMs).append(" ms");
        }
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public java.lang.String repeatText() {
        if (("none".equals(this.lastVerdictKey) || "dark".equals(this.lastVerdictKey)) && this.repeatCount % 2 == 1) {
            if ("dark".equals(this.lastVerdictKey)) {
                return com.instinct.videorecorder.Lang.tr("Still too dark. Turn on a light, or move near a window.");
            }
            return com.instinct.videorecorder.Lang.tr("Still no face in view. Try moving closer, and check that the light is on your face.");
        }
        return this.lastVerdictText;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public long repeatMs() {
        return REPEAT_SECONDS[this.repeatIndex] * 1000;
    }

    private boolean hasPermissions() {
        return checkSelfPermission("android.permission.CAMERA") == 0 && checkSelfPermission("android.permission.RECORD_AUDIO") == 0;
    }

    @Override // android.app.Activity
    public void onRequestPermissionsResult(int i, java.lang.String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == REQ_PERMS) {
            if (hasPermissions()) {
                openCamera();
            } else {
                say(com.instinct.videorecorder.Lang.tr("Camera or microphone permission is blocked. Open Android settings, apps, Accessible Video Recorder, permissions, and allow camera and microphone."));
            }
        }
    }

    private android.os.Handler bgHandler() {
        if (this.bgThread == null) {
            android.os.HandlerThread handlerThread = new android.os.HandlerThread("camera");
            this.bgThread = handlerThread;
            handlerThread.start();
            this.bg = new android.os.Handler(this.bgThread.getLooper());
        }
        return this.bg;
    }

    private int displayDegrees() {
        switch (getWindowManager().getDefaultDisplay().getRotation()) {
            case 1:
                return 90;
            case 2:
                return 180;
            case 3:
                return 270;
            default:
                return 0;
        }
    }

    private int frameRotation() {
        int displayDegrees = displayDegrees();
        if (this.facing == 1) {
            return (this.sensorOrientation + displayDegrees) % 360;
        }
        return ((this.sensorOrientation - displayDegrees) + 360) % 360;
    }

    private int recorderOrientationHint() {
        int displayDegrees = displayDegrees();
        if (this.facing == 1) {
            return ((this.sensorOrientation - displayDegrees) + 360) % 360;
        }
        return (this.sensorOrientation + displayDegrees) % 360;
    }

    private int findCameraId(int i) {
        try {
            android.hardware.camera2.CameraManager cameraManager = (android.hardware.camera2.CameraManager) getSystemService("camera");
            int i2 = i == 1 ? 0 : 1;
            for (java.lang.String str : cameraManager.getCameraIdList()) {
                java.lang.Integer num = (java.lang.Integer) cameraManager.getCameraCharacteristics(str).get(android.hardware.camera2.CameraCharacteristics.LENS_FACING);
                if (num != null && num.intValue() == i2) {
                    readLens(cameraManager, str);
                    return java.lang.Integer.parseInt(str);
                }
            }
            return -1;
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "camera list failed", e);
            return -1;
        }
    }

    private void readLens(android.hardware.camera2.CameraManager cameraManager, java.lang.String str) {
        try {
            android.hardware.camera2.CameraCharacteristics characteristics = cameraManager.getCameraCharacteristics(str);
            float[] fArr = (float[]) characteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
            android.util.SizeF sizeF = (android.util.SizeF) characteristics.get(android.hardware.camera2.CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
            if (fArr != null && fArr.length > 0) {
                this.focalMm = fArr[0];
            }
            if (sizeF != null) {
                this.sensorWmm = sizeF.getWidth();
                this.sensorHmm = sizeF.getHeight();
            }
            this.logEvent("lens " + this.focalMm + " mm, sensor " + this.sensorWmm + " by " + this.sensorHmm + " mm");
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "lens data failed", th);
        }
    }

    private static double ar(android.util.Size size) {
        return java.lang.Math.max(size.getWidth(), size.getHeight()) / java.lang.Math.max(1, java.lang.Math.min(size.getWidth(), size.getHeight()));
    }

    private android.util.Size chooseReaderSize(android.hardware.camera2.params.StreamConfigurationMap streamConfigurationMap) {
        android.util.Size[] outputSizes;
        android.util.Size size = null;
        if (streamConfigurationMap != null && (outputSizes = streamConfigurationMap.getOutputSizes(35)) != null) {
            double d = Double.MAX_VALUE;
            for (android.util.Size size2 : outputSizes) {
                int max = java.lang.Math.max(size2.getWidth(), size2.getHeight());
                int min = java.lang.Math.min(size2.getWidth(), size2.getHeight());
                if (max <= 1280) {
                    double abs = java.lang.Math.abs(max - 640) + (java.lang.Math.abs(min - 480) * 2.0d);
                    if (abs < d) {
                        size = size2;
                        d = abs;
                    }
                }
            }
        }
        return size != null ? size : new android.util.Size(640, 480);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void openCamera() {
        int i;
        if (this.recording) {
            return;
        }
        this.reconfigCount = this.reconfigCount + 1;
        this.framesSinceReconfig = 0;
        this.lastReconfigAt = android.os.SystemClock.uptimeMillis();
        releaseCamera();
        if (!hasPermissions() || !this.surfaceReady) {
            return;
        }
        int findCameraId = findCameraId(this.facing);
        boolean z = false;
        if (findCameraId < 0) {
            findCameraId = findCameraId(0);
        }
        if (findCameraId < 0) {
            say(com.instinct.videorecorder.Lang.tr("No camera was found on this phone."));
            return;
        }
        this.cameraId = findCameraId;
        this.cameraIdStr = java.lang.String.valueOf(findCameraId);
        try {
            android.hardware.camera2.CameraManager cameraManager = (android.hardware.camera2.CameraManager) getSystemService("camera");
            this.cameraManager = cameraManager;
            android.hardware.camera2.CameraCharacteristics cameraCharacteristics = cameraManager.getCameraCharacteristics(this.cameraIdStr);
            java.lang.Integer num = (java.lang.Integer) cameraCharacteristics.get(android.hardware.camera2.CameraCharacteristics.LENS_FACING);
            if (num == null || num.intValue() != 0) {
                i = 0;
            } else {
                i = 1;
            }
            this.facing = i;
            java.lang.Integer num2 = (java.lang.Integer) cameraCharacteristics.get(android.hardware.camera2.CameraCharacteristics.SENSOR_ORIENTATION);
            this.sensorOrientation = num2 == null ? 90 : num2.intValue();
            java.lang.Boolean hasFlash = (java.lang.Boolean) cameraCharacteristics.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE);
            this.flashAvailable = hasFlash != null && hasFlash.booleanValue();
            android.hardware.camera2.params.StreamConfigurationMap streamMap = (android.hardware.camera2.params.StreamConfigurationMap) cameraCharacteristics.get(android.hardware.camera2.CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            this.streamMap = streamMap;
            android.util.Size chooseReaderSize = chooseReaderSize(streamMap);
            this.previewWidth = chooseReaderSize.getWidth();
            this.previewHeight = chooseReaderSize.getHeight();
            // The still has to have the same shape as the frame the guidance judges, or the face
            // box cannot be mapped onto it and the light check measures the wrong region.
            this.photoSize = choosePhotoSize(streamMap, 0);
            // Recomputed on every camera open, not just the first: the front and back cameras
            // offer different lists, and a stale size from the other lens would be refused.
            this.highResSize = chooseHighResSize(streamMap);
            this.highResCandidates = highResCandidateList(streamMap);
            this.highResCandidate = 0;
            this.highResWithPreview = false;
            if (this.jpegSizeList.length() == 0) {
                try {
                    android.util.Size[] all = streamMap.getOutputSizes(256);
                    java.lang.StringBuilder list = new java.lang.StringBuilder();
                    for (int si = 0; si < all.length; si++) {
                        list.append(all[si].getWidth()).append("x").append(all[si].getHeight()).append(" ");
                    }
                    this.jpegSizeList = list.toString().trim();
                    logEvent("JPEG sizes the camera offers: " + this.jpegSizeList);
                    try {
                        android.util.Size[] high = streamMap.getHighResolutionOutputSizes(256);
                        if (high == null || high.length == 0) {
                            this.highResList = "none offered";
                        } else {
                            java.lang.StringBuilder hl = new java.lang.StringBuilder();
                            for (int hi = 0; hi < high.length; hi++) {
                                hl.append(high[hi].getWidth()).append("x").append(high[hi].getHeight()).append(" ");
                            }
                            this.highResList = hl.toString().trim();
                        }
                    } catch (java.lang.Throwable thHigh) {
                        this.highResList = "could not be read";
                    }
                    logEvent("high resolution JPEG sizes: " + this.highResList);
                } catch (java.lang.Throwable th) {
                    this.jpegSizeList = "could not be read";
                }
            }
            int i2 = this.prefs.getInt(this.facing == 1 ? "rot_front" : "rot_back", -1);
            this.previewRotation = (i2 < 0 || i2 % 90 != 0) ? frameRotation() : i2;
            if (i2 >= 0 && i2 % 90 == 0) {
                z = true;
            }
            this.rotLocked = z;
            this.centreLatch.reset();
            closeReader();
            android.media.ImageReader newInstance = android.media.ImageReader.newInstance(this.previewWidth, this.previewHeight, 35, 2);
            this.reader = newInstance;
            newInstance.setOnImageAvailableListener(this.imageListener, bgHandler());
            if (this.photoMode) {
                openPhotoReader();
            }
            this.cameraManager.openCamera(this.cameraIdStr, this.deviceCallback, bgHandler());
        } catch (java.lang.SecurityException e) {
            say(com.instinct.videorecorder.Lang.tr("The camera needs permission. Allow camera and microphone, then try again."));
        } catch (java.lang.Exception e2) {
            android.util.Log.w(TAG, "camera open failed", e2);
            say(com.instinct.videorecorder.Lang.tr("The camera could not start. Double tap Switch camera to try again."));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createSession(boolean z) {
        this.sessionAttempt = 0;
        attemptSession(z);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void attemptSession(final boolean z) {
        android.view.Surface surface;
        if (this.cameraDevice == null || !this.surfaceReady || this.holder == null) {
            return;
        }
        boolean z2 = true;
        boolean z3 = this.reader != null;
        if (z) {
            int i = this.sessionAttempt;
            if (i == 1) {
                z2 = false;
            } else if (i == 2) {
                z3 = false;
            } else if (i >= 3) {
                return;
            }
        }
        final boolean z2f = z2;
        try {
            android.hardware.camera2.CameraCaptureSession cameraCaptureSession = this.session;
            if (cameraCaptureSession != null) {
                cameraCaptureSession.close();
                this.session = null;
            }
            this.sessionReady = false;
            java.util.ArrayList arrayList = new java.util.ArrayList();
            if (z2) {
                arrayList.add(this.holder.getSurface());
            }
            if (z3) {
                arrayList.add(this.reader.getSurface());
            }
            if (z && (surface = this.recorderSurface) != null) {
                arrayList.add(surface);
            }
            android.media.ImageReader imageReader = this.photoReader;
            if (imageReader != null) {
                arrayList.add(imageReader.getSurface());
            }
            if (arrayList.isEmpty()) {
                return;
            }
            this.cameraDevice.createCaptureSession(arrayList, new android.hardware.camera2.CameraCaptureSession.StateCallback() { // from class: com.instinct.videorecorder.MainActivity.22
                @Override // android.hardware.camera2.CameraCaptureSession.StateCallback
                public void onConfigured(android.hardware.camera2.CameraCaptureSession cameraCaptureSession2) {
                    com.instinct.videorecorder.MainActivity.this.session = cameraCaptureSession2;
                    com.instinct.videorecorder.MainActivity.this.sessionReady = true;
                    com.instinct.videorecorder.MainActivity.this.logEvent("session ready, preview " + z2f + ", recorder " + z);
                    com.instinct.videorecorder.MainActivity.this.startRepeating(z, z2f);
                    if (com.instinct.videorecorder.MainActivity.this.retryNormalShot) {
                        com.instinct.videorecorder.MainActivity.this.retryNormalShot = false;
                        com.instinct.videorecorder.MainActivity.this.ui.postDelayed(new java.lang.Runnable() {
                            @Override // java.lang.Runnable
                            public void run() {
                                if (com.instinct.videorecorder.MainActivity.this.photoMode) {
                                    com.instinct.videorecorder.MainActivity.this.lastPhotoAt = 0L;
                                    com.instinct.videorecorder.MainActivity.this.takePhoto(false);
                                }
                            }
                        }, 500L);
                    }
                    if (z && com.instinct.videorecorder.MainActivity.this.pendingRecordStart) {
                        com.instinct.videorecorder.MainActivity.this.startRecorderNow();
                    }
                }

                @Override // android.hardware.camera2.CameraCaptureSession.StateCallback
                public void onConfigureFailed(android.hardware.camera2.CameraCaptureSession cameraCaptureSession2) {
                    com.instinct.videorecorder.MainActivity.this.sessionReady = false;
                    com.instinct.videorecorder.MainActivity.this.logEvent("session failed, attempt " + com.instinct.videorecorder.MainActivity.this.sessionAttempt);
                    android.util.Log.w(com.instinct.videorecorder.MainActivity.TAG, "camera session failed, attempt " + com.instinct.videorecorder.MainActivity.this.sessionAttempt);
                    if (z && com.instinct.videorecorder.MainActivity.this.sessionAttempt < 2) {
                        com.instinct.videorecorder.MainActivity.access$4808(com.instinct.videorecorder.MainActivity.this);
                        com.instinct.videorecorder.MainActivity.this.attemptSession(true);
                    } else if (!z && com.instinct.videorecorder.MainActivity.this.photoMode && com.instinct.videorecorder.MainActivity.this.sessionAttempt < 2) {
                        // The still stream is the biggest target in the session, so it is the
                        // first thing to give up when the phone refuses the combination. He gets
                        // a smaller photo rather than no photo, and the report says so.
                        com.instinct.videorecorder.MainActivity.access$4808(com.instinct.videorecorder.MainActivity.this);
                        com.instinct.videorecorder.MainActivity.this.shrinkPhotoSize();
                        com.instinct.videorecorder.MainActivity.this.attemptSession(false);
                    } else if (z && com.instinct.videorecorder.MainActivity.this.pendingRecordStart) {
                        com.instinct.videorecorder.MainActivity.this.pendingRecordStart = false;
                        com.instinct.videorecorder.MainActivity.this.runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.22.1
                            @Override // java.lang.Runnable
                            public void run() {
                                com.instinct.videorecorder.MainActivity.this.safeReleaseRecorder();
                                com.instinct.videorecorder.MainActivity.this.recorderSurface = null;
                                com.instinct.videorecorder.MainActivity.this.createSession(false);
                                com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Recording could not start. Double tap Start recording to try again."));
                            }
                        });
                    }
                }
            }, bgHandler());
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "session create failed", e);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRepeating(boolean z, boolean z2) {
        android.hardware.camera2.CameraDevice cameraDevice;
        android.view.Surface surface;
        android.view.SurfaceHolder surfaceHolder;
        if (this.session == null || (cameraDevice = this.cameraDevice) == null) {
            return;
        }
        try {
            android.hardware.camera2.CaptureRequest.Builder createCaptureRequest = cameraDevice.createCaptureRequest(z ? 3 : 1);
            if (z2 && (surfaceHolder = this.holder) != null) {
                createCaptureRequest.addTarget(surfaceHolder.getSurface());
            }
            android.media.ImageReader imageReader = this.reader;
            if (imageReader != null) {
                createCaptureRequest.addTarget(imageReader.getSurface());
            }
            if (z && (surface = this.recorderSurface) != null) {
                createCaptureRequest.addTarget(surface);
            }
            try {
                createCaptureRequest.set(android.hardware.camera2.CaptureRequest.CONTROL_AF_MODE, 3);
            } catch (java.lang.Exception e) {
            }
            try {
                createCaptureRequest.set(android.hardware.camera2.CaptureRequest.CONTROL_AE_MODE, 1);
            } catch (java.lang.Exception e2) {
            }
            this.session.setRepeatingRequest(createCaptureRequest.build(), null, bgHandler());
        } catch (java.lang.Exception e3) {
            android.util.Log.w(TAG, "repeating request failed", e3);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyPreviewMirror() {
        android.widget.CheckBox checkBox;
        boolean z = this.facing == 1;
        android.view.SurfaceView surfaceView = this.preview;
        if (surfaceView != null) {
            surfaceView.setScaleX(z ? -1.0f : 1.0f);
        }
    }

    /** Switches between video and photo. Video is the default every time the app opens. */
    public void setPhotoMode(boolean on) {
        if (this.recording) {
            say(com.instinct.videorecorder.Lang.tr("Stop the recording first."));
            return;
        }
        if (this.photoMode == on) {
            return;
        }
        this.photoMode = on;
        this.autoPhoto = on;
        if (on) {
            loadShutter();
        }
        if (on) {
            openPhotoReader();
        } else {
            closePhotoReader();
        }
        updateUi();
        say(com.instinct.videorecorder.Lang.tr(on ? "Photo mode on." : "Video mode on."));
        if (on) {
            say(com.instinct.videorecorder.Lang.tr("Auto photo on. A photo is taken each time your face comes to the centre."));
        }
        logEvent("photo mode " + on + ", still size " + (this.photoSize == null ? "none" : this.photoSize.getWidth() + "x" + this.photoSize.getHeight()));
        createSession(this.recording);
        if (on && this.autoPhoto && this.centredNow) {
            // He is already in the centre, so the arrival he wants a photo of has already
            // happened. Take it now rather than waiting for him to move out and back.
            this.ui.postDelayed(new java.lang.Runnable() {
                @Override // java.lang.Runnable
                public void run() {
                    if (com.instinct.videorecorder.MainActivity.this.photoMode && com.instinct.videorecorder.MainActivity.this.autoPhoto) {
                        com.instinct.videorecorder.MainActivity.this.takePhoto(false);
                    }
                }
            }, 900L);
        }
    }

    public void setAutoPhoto(boolean on) {
        this.autoPhoto = on;
        updateUi();
        if (on) {
            say(com.instinct.videorecorder.Lang.tr("Auto photo on. A photo is taken each time your face comes to the centre."));
            if (this.centredNow) {
                takePhoto();
            }
        } else {
            say(com.instinct.videorecorder.Lang.tr("Auto photo off. Use the Take a photo button."));
        }
    }

    private void updateModeLabels() {
        if (this.btnMode != null) {
            java.lang.String label = com.instinct.videorecorder.Lang.tr(this.photoMode ? "Video mode" : "Photo mode");
            boolean changed = !label.equals(this.lastModeLabel);
            this.lastModeLabel = label;
            this.btnMode.setText(label);
            this.btnMode.setContentDescription(label);
            applyTextLocale(this.btnMode);
            if (changed && this.btnMode.isShown()) {
                try {
                    this.btnMode.announceForAccessibility(label);
                } catch (java.lang.Throwable th) {
                }
            }
        }
        if (this.btnAuto != null) {
            java.lang.String label2 = com.instinct.videorecorder.Lang.tr(this.autoPhoto ? "Auto photo on" : "Auto photo off");
            boolean changed2 = !label2.equals(this.lastAutoLabel);
            this.lastAutoLabel = label2;
            this.btnAuto.setText(label2);
            this.btnAuto.setContentDescription(label2);
            applyTextLocale(this.btnAuto);
            if (changed2 && this.btnAuto.isShown()) {
                try {
                    this.btnAuto.announceForAccessibility(label2);
                } catch (java.lang.Throwable th2) {
                }
            }
        }
    }

    /** The largest still the camera offers, or the largest under maxLongEdge when falling back. */
    /**
     * The largest still that has the same shape as the frame the guidance judges.
     *
     * His 8.5 report showed a 2336x1080 still, which is 2.16 to 1 against the 4:3 analysis frame:
     * the face box then maps onto the wrong pixels and the light check measures somewhere that is
     * not his face, and he gets 2.5 megapixels when his camera offers far more. Shape first, then
     * size; a differently shaped size is used only when the camera offers nothing else.
     */
    private android.util.Size choosePhotoSize(android.hardware.camera2.params.StreamConfigurationMap map, int maxLongEdge) {
        if (map == null) {
            return null;
        }
        android.util.Size[] sizes = null;
        try {
            sizes = map.getOutputSizes(256);
        } catch (java.lang.Throwable th) {
        }
        if (sizes == null || sizes.length == 0) {
            return null;
        }
        double target = (this.previewWidth > 0 && this.previewHeight > 0) ? ((double) this.previewWidth) / ((double) this.previewHeight) : 0.0d;
        android.util.Size bestSame = null;
        long bestSamePixels = 0L;
        android.util.Size bestAny = null;
        long bestAnyPixels = 0L;
        for (int i = 0; i < sizes.length; i++) {
            android.util.Size size = sizes[i];
            if (maxLongEdge > 0 && java.lang.Math.max(size.getWidth(), size.getHeight()) > maxLongEdge) {
                continue;
            }
            long pixels = ((long) size.getWidth()) * ((long) size.getHeight());
            if (pixels > bestAnyPixels) {
                bestAnyPixels = pixels;
                bestAny = size;
            }
            if (target > 0.0d) {
                double aspect = ((double) size.getWidth()) / ((double) size.getHeight());
                if (java.lang.Math.abs(aspect - target) <= 0.01d * target && pixels > bestSamePixels) {
                    bestSamePixels = pixels;
                    bestSame = size;
                }
            }
        }
        // He asked for the biggest photo his camera can take. Shape matters because the face box
        // has to land on his face, but not at the price of most of the pixels: a 4:3 size is used
        // only when it is at least six tenths of the biggest one, otherwise the biggest of any
        // shape wins and the box is mapped by aspect instead.
        long samePixels = bestSame == null ? 0L : ((long) bestSame.getWidth()) * ((long) bestSame.getHeight());
        if (bestSame != null && samePixels * 10L >= bestAnyPixels * 6L) {
            this.sizeChoiceWhy = "largest 4:3 " + bestSame.getWidth() + "x" + bestSame.getHeight() + " kept, it is at least six tenths of the biggest of any shape " + (bestAny == null ? "none" : bestAny.getWidth() + "x" + bestAny.getHeight());
            return bestSame;
        }
        if (bestAny != null) {
            this.sizeChoiceWhy = "biggest of any shape " + bestAny.getWidth() + "x" + bestAny.getHeight() + " chosen over the largest 4:3 " + (bestSame == null ? "none offered" : bestSame.getWidth() + "x" + bestSame.getHeight()) + ", the face box is mapped by aspect instead";
            return bestAny;
        }
        return sizes[0];
    }

    /**
     * The large still sizes to try, best first: the 4:3 ones biggest first, then the rest.
     *
     * A camera can advertise a size and still refuse a session for it. His front camera did
     * exactly that with 4128x3096, and the first refusal used to end the large still for the
     * whole session. Now one refusal costs one attempt and the next size is tried.
     */
    private android.util.Size[] highResCandidateList(android.hardware.camera2.params.StreamConfigurationMap map) {
        if (map == null) {
            return new android.util.Size[0];
        }
        android.util.Size[] all = null;
        try {
            all = map.getHighResolutionOutputSizes(256);
        } catch (java.lang.Throwable th) {
        }
        if (all == null || all.length == 0) {
            return new android.util.Size[0];
        }
        android.util.Size[] order = new android.util.Size[all.length];
        int n = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < all.length; i++) {
                double aspect = ((double) all[i].getWidth()) / ((double) all[i].getHeight());
                boolean isFourThree = java.lang.Math.abs(aspect - 1.3333d) <= 0.03d;
                if ((pass == 0) == isFourThree) {
                    order[n] = all[i];
                    n++;
                }
            }
        }
        // Biggest first inside each group.
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double ai = ((double) order[i].getWidth()) / ((double) order[i].getHeight());
                double aj = ((double) order[j].getWidth()) / ((double) order[j].getHeight());
                boolean si = java.lang.Math.abs(ai - 1.3333d) <= 0.03d;
                boolean sj = java.lang.Math.abs(aj - 1.3333d) <= 0.03d;
                long pi = ((long) order[i].getWidth()) * order[i].getHeight();
                long pj = ((long) order[j].getWidth()) * order[j].getHeight();
                if (si == sj && pj > pi) {
                    android.util.Size tmp = order[i];
                    order[i] = order[j];
                    order[j] = tmp;
                }
            }
        }
        int keep = java.lang.Math.min(3, n);
        android.util.Size[] out = new android.util.Size[keep];
        for (int i = 0; i < keep; i++) {
            out[i] = order[i];
        }
        return out;
    }

    /**
     * The large still the camera only offers through the high-resolution list.
     *
     * These sizes cannot live in a session that also carries the preview and the analysis stream,
     * so a photo taken this way costs a session rebuild: the preview freezes and the tone stops for
     * the length of one reconfiguration. That is why it is opt-in per shot, guarded by a timeout,
     * and falls straight back to the ordinary capture if anything at all goes wrong.
     */
    private android.util.Size chooseHighResSize(android.hardware.camera2.params.StreamConfigurationMap map) {
        if (map == null) {
            return null;
        }
        android.util.Size[] sizes = null;
        try {
            sizes = map.getHighResolutionOutputSizes(256);
        } catch (java.lang.Throwable th) {
        }
        if (sizes == null || sizes.length == 0) {
            return null;
        }
        double target = (this.previewWidth > 0 && this.previewHeight > 0) ? ((double) this.previewWidth) / ((double) this.previewHeight) : 1.3333d;
        android.util.Size bestSame = null;
        long bestSamePixels = 0L;
        android.util.Size bestAny = null;
        long bestAnyPixels = 0L;
        for (int i = 0; i < sizes.length; i++) {
            android.util.Size size = sizes[i];
            long pixels = ((long) size.getWidth()) * ((long) size.getHeight());
            if (pixels > bestAnyPixels) {
                bestAnyPixels = pixels;
                bestAny = size;
            }
            double aspect = ((double) size.getWidth()) / ((double) size.getHeight());
            if (java.lang.Math.abs(aspect - target) <= 0.02d * target && pixels > bestSamePixels) {
                bestSamePixels = pixels;
                bestSame = size;
            }
        }
        return bestSame != null ? bestSame : bestAny;
    }

    private void shrinkPhotoSize() {
        android.util.Size smaller = choosePhotoSize(this.streamMap, 1920);
        if (smaller == null) {
            return;
        }
        this.photoSize = smaller;
        if (this.photoMode) {
            openPhotoReader();
        }
        logEvent("still size reduced to " + smaller.getWidth() + "x" + smaller.getHeight());
    }

    private void openPhotoReader() {
        if (this.photoSize == null) {
            this.photoSize = choosePhotoSize(this.streamMap, 0);
        }
        if (this.photoSize == null) {
            return;
        }
        closePhotoReader();
        try {
            this.photoReader = android.media.ImageReader.newInstance(this.photoSize.getWidth(), this.photoSize.getHeight(), 256, 2);
            this.photoReader.setOnImageAvailableListener(this.photoListener, bgHandler());
        } catch (java.lang.Throwable th) {
            this.photoReader = null;
            android.util.Log.w(TAG, "photo reader failed", th);
        }
    }

    private void closePhotoReader() {
        android.media.ImageReader imageReader = this.photoReader;
        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (java.lang.RuntimeException e) {
            }
            this.photoReader = null;
        }
    }

    private int jpegOrientation() {
        int rotation = this.previewRotation % 360;
        if (rotation < 0) {
            rotation += 360;
        }
        return rotation;
    }

    /**
     * One still, straight from the still stream at the camera's own largest size. The preview and
     * the detector keep running on the small stream, so the guidance and the tones do not stop.
     */
    public void takePhoto() {
        takePhoto(false);
    }

    /** Turns the torch on or off through the running session's repeating request. */
    private void setTorchOn(boolean want) {
        if (this.session == null || this.cameraDevice == null) {
            return;
        }
        try {
            android.hardware.camera2.CaptureRequest.Builder b = this.cameraDevice.createCaptureRequest(3);
            if (this.holder != null) {
                b.addTarget(this.holder.getSurface());
            }
            if (this.reader != null) {
                b.addTarget(this.reader.getSurface());
            }
            if (this.recorderSurface != null) {
                b.addTarget(this.recorderSurface);
            }
            b.set(android.hardware.camera2.CaptureRequest.CONTROL_AF_MODE, java.lang.Integer.valueOf(3));
            b.set(android.hardware.camera2.CaptureRequest.CONTROL_AE_MODE, java.lang.Integer.valueOf(1));
            b.set(android.hardware.camera2.CaptureRequest.FLASH_MODE, java.lang.Integer.valueOf(want
                    ? android.hardware.camera2.CaptureRequest.FLASH_MODE_TORCH
                    : android.hardware.camera2.CaptureRequest.FLASH_MODE_OFF));
            this.session.setRepeatingRequest(b.build(), null, bgHandler());
            this.torchHeld = want;
            logEvent(want ? "torch held on for the recording" : "torch released");
        } catch (java.lang.Throwable th) {
            this.torchHeld = false;
            if (want) {
                this.torchRefusals++;
                logEvent("the camera refused the torch while recording: " + th);
                say(com.instinct.videorecorder.Lang.tr("The camera would not keep the light on while recording."));
            }
        }
    }

    /** The front camera has no LED, so the screen itself is the light. */
    private void setScreenLight(boolean on) {
        try {
            if (on) {
                android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
                this.savedBrightness = lp.screenBrightness;
                lp.screenBrightness = 1.0f;
                getWindow().setAttributes(lp);
                if (this.screenLight != null) {
                    this.screenLight.setVisibility(android.view.View.VISIBLE);
                }
                this.screenLightUses++;
                logEvent("screen light on");
            } else {
                if (this.screenLight != null) {
                    this.screenLight.setVisibility(android.view.View.GONE);
                }
                android.view.WindowManager.LayoutParams lp2 = getWindow().getAttributes();
                lp2.screenBrightness = this.savedBrightness;
                getWindow().setAttributes(lp2);
                logEvent("screen light off");
            }
        } catch (java.lang.Throwable th) {
            logEvent("screen light failed: " + th);
        }
    }

    /** Called on every change of the light switch and on start and stop of a recording. */
    private void applyVideoLight() {
        if (!this.recording) {
            if (this.torchHeld) {
                setTorchOn(false);
            }
            setScreenLight(false);
            return;
        }
        if (this.videoLight && this.facing == 0 && this.flashAvailable) {
            setTorchOn(true);
        } else {
            setTorchOn(false);
        }
        if (this.videoLight && this.facing == 1) {
            setScreenLight(true);
        } else {
            setScreenLight(false);
        }
    }

    /** The recording light switch reads its own state out on focus. */
    private void updateVideoLightLabel() {
        if (this.videoLightBox == null) {
            return;
        }
        java.lang.String state = this.videoLight
                ? (this.facing == 1 ? "Keep a light on while recording: on. On the front camera the screen turns white."
                                    : "Keep a light on while recording: on. The back camera light stays lit.")
                : "Keep a light on while recording: off.";
        this.videoLightBox.setContentDescription(com.instinct.videorecorder.Lang.tr(state));
    }

    /**
     * Whether this still should fire the flash.
     *
     * Auto only, and only when the light the guidance already measures is low, so the flash is
     * never a surprise in a lit room. It never fires while recording, because the recording is
     * the thing he cannot redo.
     */
    private boolean shouldFlash() {
        if (!this.flashAuto || !this.flashAvailable || this.recording) {
            return false;
        }
        int light = this.curBoxLuma >= 0 ? this.curBoxLuma : this.lastLuma;
        return light >= 0 && light < 80;
    }

    /** The switch reads its own state out, so focus tells him off or auto without a press. */
    private void updateFlashLabel() {
        if (this.flashBox == null) {
            return;
        }
        java.lang.String state = !this.flashAvailable
                ? "Flashlight for photos. This camera has no flash."
                : (this.flashAuto ? "Flashlight for photos: auto. It fires only when the light is low."
                                   : "Flashlight for photos: off.");
        this.flashBox.setContentDescription(com.instinct.videorecorder.Lang.tr(state));
    }

    /** One place that counts a lost shot and names the stage it was lost at. */
    private void photoLost(java.lang.String stage, java.lang.String sayLine) {
        this.lastFailStage = stage;
        this.photosFailed++;
        this.photoBusy = false;
        this.captureRetryArmed = false;
        if (stage.startsWith("capture request")) {
            this.failCapture++;
        } else if (stage.startsWith("large still save")) {
            this.failLargeSave++;
        } else if (stage.startsWith("ordinary save")) {
            this.failOrdSave++;
        } else if (stage.startsWith("file write")) {
            this.failWrite++;
        }
        logEvent("photo lost at " + stage);
        say(com.instinct.videorecorder.Lang.tr(sayLine));
    }

    /**
     * @param mustBeTight true for every automatic shot: it is refused outside the tight band, so
     *                    no future change can quietly let a photo out of the margin the tone is
     *                    allowed to keep sounding in. The button he presses is not refused.
     */
    private volatile boolean mustBeTightRetry;

    public boolean takePhoto(boolean mustBeTight) {
        this.mustBeTightRetry = mustBeTight;
        if (!this.photoMode) {
            return false;
        }
        if (mustBeTight && !this.centreLatch.tight()) {
            return false;
        }
        if (this.photoBusy) {
            // The camera is still writing or rebuilding. Nothing was taken.
            return false;
        }
        if (this.photoReader == null || this.session == null || !this.sessionReady || this.cameraDevice == null) {
            // The session is being rebuilt, which is normal for a moment after a large still or a
            // camera switch. A 12 megapixel write plus a session rebuild can take seconds on this
            // phone, so wait up to three and a half seconds rather than count a failure he would
            // hear as an error.
            this.photoBusy = false;
            if (this.shotTries < 10) {
                this.shotTries++;
                this.ui.postDelayed(new java.lang.Runnable() {
                    @Override // java.lang.Runnable
                    public void run() {
                        com.instinct.videorecorder.MainActivity.this.takePhoto(mustBeTightRetry);
                    }
                }, 350L);
            } else {
                this.shotTries = 0;
                this.failNotReady++;
                this.lastFailStage = "photo mode never came back";
                say(com.instinct.videorecorder.Lang.tr("Photo mode is still starting. One moment."));
            }
            return false;
        }
        this.shotTries = 0;
        long now = android.os.SystemClock.uptimeMillis();
        if (now - this.lastPhotoAt < 1200L) {
            return false;
        }
        this.lastPhotoAt = now;
        this.photoBusy = true;
        this.lastShotHighRes = false;
        boolean accepted = false;
        // Silence after the shot, so he can act on what he was just told. The tones keep going;
        // only speech waits, and it comes back on his next arrival in the centre.
        this.photoQuiet = true;
        this.lastShotDx = this.curDx;
        this.lastShotDy = this.curDy;
        this.shotFrameNo = this.frameNo;
        this.shotCxPct = (int) java.lang.Math.round((this.curBoxX + (this.curBoxW / 2.0d)) * 100.0d);
        this.shotCyPct = (int) java.lang.Math.round((this.curBoxY + (this.curBoxH / 2.0d)) * 100.0d);
        this.shotRot = this.rotLocked ? 1 : 0;
        if (this.highResSize != null && !this.highResBroken && !this.recording) {
            // The camera has to be reconfigured for the large still, and that is a moment of
            // silence. Silence makes him think the work stopped, so he hears why it is quiet.
            say(com.instinct.videorecorder.Lang.tr("Taking the big photo. One moment."));
            captureHighRes();
            return true;
        }
        this.shotLiveLuma = this.curBoxLuma;
        this.shotBoxX = this.curBoxX;
        this.shotBoxY = this.curBoxY;
        this.shotBoxW = this.curBoxW;
        this.shotBoxH = this.curBoxH;
        this.shotFaces = this.snap == null ? 0 : this.snap.boxes;
        this.shotYaw = this.yawState;
        this.shotPitch = this.pitchState;
        this.shotRoll = this.rollState;
        com.instinct.videorecorder.MpFaceMesh.Mesh shotMesh = this.lastMesh;
        this.shotDistCm = (shotMesh != null && shotMesh.found) ? shotMesh.distanceCm : 0.0d;
        com.instinct.videorecorder.MpSeg.Reading shotSeg = this.lastSeg;
        this.shotBacklit = shotSeg != null && shotSeg.ok && shotSeg.backlit;
        try {
            android.hardware.camera2.CaptureRequest.Builder builder = this.cameraDevice.createCaptureRequest(2);
            builder.addTarget(this.photoReader.getSurface());
            if (this.holder != null) {
                builder.addTarget(this.holder.getSurface());
            }
            if (this.reader != null) {
                builder.addTarget(this.reader.getSurface());
            }
            try {
                builder.set(android.hardware.camera2.CaptureRequest.CONTROL_AF_MODE, 3);
            } catch (java.lang.Throwable th) {
            }
            try {
                builder.set(android.hardware.camera2.CaptureRequest.CONTROL_AE_MODE, 1);
            } catch (java.lang.Throwable th2) {
            }
            try {
                builder.set(android.hardware.camera2.CaptureRequest.JPEG_ORIENTATION, java.lang.Integer.valueOf(jpegOrientation()));
            } catch (java.lang.Throwable th3) {
            }
            try {
                if (shouldFlash()) {
                    builder.set(android.hardware.camera2.CaptureRequest.FLASH_MODE, java.lang.Integer.valueOf(android.hardware.camera2.CaptureRequest.FLASH_MODE_SINGLE));
                    this.flashFires++;
                    logEvent("flash fired for the still, light was low");
                } else {
                    builder.set(android.hardware.camera2.CaptureRequest.FLASH_MODE, java.lang.Integer.valueOf(android.hardware.camera2.CaptureRequest.FLASH_MODE_OFF));
                }
            } catch (java.lang.Throwable thFlash) {
            }
            final boolean screenShot = this.facing == 1 && shouldFlash();
            if (screenShot) {
                setScreenLight(true);
            }
            this.session.capture(builder.build(), null, bgHandler());
            // The click goes at the instant the capture is handed to the camera, not when the
            // file lands, so what he hears is the shot itself.
            playShutter();
            accepted = true;
            if (screenShot) {
                this.ui.postDelayed(new java.lang.Runnable() {
                    @Override // java.lang.Runnable
                    public void run() {
                        if (!com.instinct.videorecorder.MainActivity.this.recording) {
                            com.instinct.videorecorder.MainActivity.this.setScreenLight(false);
                        }
                    }
                }, 1200L);
            }
        } catch (java.lang.Throwable th4) {
            android.util.Log.w(TAG, "still capture failed", th4);
            this.photoBusy = false;
            if (!this.captureRetryArmed) {
                // One silent second attempt before he is told anything. The usual cause is the
                // session being rebuilt at the instant the press landed, and that rebuild is the
                // app's own doing, so he should not hear it as his mistake.
                this.captureRetryArmed = true;
                this.retriesAfterFailure++;
                this.lastFailStage = "capture request, retried silently";
                logEvent("still capture failed, retrying once: " + th4);
                this.retryNormalShot = true;
                try {
                    createSession(false);
                } catch (java.lang.Throwable thRetrySession) {
                    this.retryNormalShot = false;
                    photoLost("capture request, the retry could not start", "The photo could not be taken.");
                }
            } else {
                photoLost("capture request, twice", "The photo could not be taken.");
            }
        }
        return accepted;
    }

    /**
     * One still at the camera's own large size, in a session of its own.
     *
     * The large sizes cannot share a session with the preview and the analysis stream, so the
     * guidance session is closed, the still-only session takes the shot, and the guidance session
     * is rebuilt the moment the file is written. Every failure path ends in the same place: rebuild
     * the guidance session and let him take an ordinary photo. Nothing here can leave him without
     * guidance.
     */
    private void captureHighRes() {
        this.reconfigCount = this.reconfigCount + 1;
        this.framesSinceReconfig = 0;
        this.lastReconfigAt = android.os.SystemClock.uptimeMillis();
        this.highResPending = true;
        this.highResStartedAt = android.os.SystemClock.uptimeMillis();
        try {
            android.hardware.camera2.CameraCaptureSession old = this.session;
            if (old != null) {
                try {
                    old.close();
                } catch (java.lang.Throwable th) {
                }
                this.session = null;
            }
            this.sessionReady = false;
            closeHighResReader();
            if (this.highResCandidates == null || this.highResCandidates.length == 0) {
                highResFailed("the camera offers no large still size");
                return;
            }
            if (this.highResCandidate >= this.highResCandidates.length) {
                highResFailed("every large size was refused");
                return;
            }
            android.util.Size target = this.highResCandidates[this.highResCandidate];
            this.highResSize = target;
            this.highResTried = this.highResTried.length() == 0 ? (target + (this.highResWithPreview ? " with preview" : " alone"))
                    : (this.highResTried + ", " + target + (this.highResWithPreview ? " with preview" : " alone"));
            this.highResReader = android.media.ImageReader.newInstance(target.getWidth(), target.getHeight(), 256, 2);
            this.highResReader.setOnImageAvailableListener(this.highResListener, bgHandler());
            java.util.ArrayList arrayList = new java.util.ArrayList();
            arrayList.add(this.highResReader.getSurface());
            if (this.highResWithPreview && this.holder != null) {
                arrayList.add(this.holder.getSurface());
            }
            this.cameraDevice.createCaptureSession(arrayList, new android.hardware.camera2.CameraCaptureSession.StateCallback() {
                @Override // android.hardware.camera2.CameraCaptureSession.StateCallback
                public void onConfigured(android.hardware.camera2.CameraCaptureSession session) {
                    if (com.instinct.videorecorder.MainActivity.this.highResReader == null) {
                        // The attempt was already given up (the six second watchdog, or a newer
                        // press). Close this session rather than capture into nothing.
                        try {
                            session.close();
                        } catch (java.lang.Throwable thStale) {
                        }
                        return;
                    }
                    try {
                        com.instinct.videorecorder.MainActivity.this.session = session;
                        com.instinct.videorecorder.MainActivity.this.sessionReady = true;
                        android.hardware.camera2.CaptureRequest.Builder builder = com.instinct.videorecorder.MainActivity.this.cameraDevice.createCaptureRequest(2);
                        builder.addTarget(com.instinct.videorecorder.MainActivity.this.highResReader.getSurface());
                        try {
                            builder.set(android.hardware.camera2.CaptureRequest.CONTROL_AF_MODE, 3);
                        } catch (java.lang.Throwable th) {
                        }
                        try {
                            builder.set(android.hardware.camera2.CaptureRequest.CONTROL_AE_MODE, 1);
                        } catch (java.lang.Throwable th2) {
                        }
                        try {
                            builder.set(android.hardware.camera2.CaptureRequest.JPEG_ORIENTATION, java.lang.Integer.valueOf(com.instinct.videorecorder.MainActivity.this.jpegOrientation()));
                        } catch (java.lang.Throwable th3) {
                        }
                        try {
                            if (com.instinct.videorecorder.MainActivity.this.shouldFlash()) {
                                builder.set(android.hardware.camera2.CaptureRequest.FLASH_MODE, java.lang.Integer.valueOf(android.hardware.camera2.CaptureRequest.FLASH_MODE_SINGLE));
                                com.instinct.videorecorder.MainActivity.this.flashFires++;
                                com.instinct.videorecorder.MainActivity.this.logEvent("flash fired for the large still, light was low");
                            } else {
                                builder.set(android.hardware.camera2.CaptureRequest.FLASH_MODE, java.lang.Integer.valueOf(android.hardware.camera2.CaptureRequest.FLASH_MODE_OFF));
                            }
                        } catch (java.lang.Throwable thFlash) {
                        }
                        com.instinct.videorecorder.MainActivity.this.lastShotHighRes = true;
                        session.capture(builder.build(), null, com.instinct.videorecorder.MainActivity.this.bgHandler());
                        com.instinct.videorecorder.MainActivity.this.playShutter();
                        com.instinct.videorecorder.MainActivity.this.logEvent("high resolution capture at " + com.instinct.videorecorder.MainActivity.this.highResSize);
                    } catch (java.lang.Throwable th4) {
                        com.instinct.videorecorder.MainActivity.this.highResAdvance("capture request failed: " + th4);
                    }
                }

                @Override // android.hardware.camera2.CameraCaptureSession.StateCallback
                public void onConfigureFailed(android.hardware.camera2.CameraCaptureSession session) {
                    com.instinct.videorecorder.MainActivity.this.highResAdvance("session refused the large still");
                }
            }, bgHandler());
        } catch (java.lang.Throwable th) {
            highResAdvance("could not start: " + th);
        }
    }

    /**
     * One attempt at the large still failed. Try the same sizes again with the preview in the
     * session, then the next size down, and only give the large still up when nothing is left.
     */
    private void highResAdvance(java.lang.String why) {
        logEvent("large still attempt failed: " + why);
        this.highResPending = false;
        this.photoBusy = true;
        closeHighResReader();
        if (!this.highResWithPreview) {
            // Some cameras will not configure a session carrying only the huge JPEG surface.
            this.highResWithPreview = true;
            this.highResCandidate = 0;
            captureHighRes();
            return;
        }
        this.highResCandidate++;
        if (this.highResCandidates != null && this.highResCandidate < this.highResCandidates.length) {
            captureHighRes();
            return;
        }
        highResFailed("every large size was refused: " + why);
    }

    /** Anything wrong with the large still ends here: rebuild guidance, offer an ordinary photo. */
    private void highResFailed(java.lang.String why) {
        if (why.startsWith("no picture")) {
            this.failLargeTimeout++;
            this.lastFailStage = "large still, no picture in six seconds";
        } else {
            this.failLargeSession++;
            this.lastFailStage = "large still, session or request refused";
        }
        this.highResBroken = true;
        this.highResPending = false;
        this.photoBusy = false;
        this.lastShotHighRes = false;
        logEvent("large still given up: " + why);
        closeHighResReader();
        this.retryNormalShot = true;
        try {
            createSession(false);
        } catch (java.lang.Throwable th) {
            this.retryNormalShot = false;
        }
        say(com.instinct.videorecorder.Lang.tr("The big photo did not work on this phone, so this one is at the normal size."));
    }

    private final android.media.ImageReader.OnImageAvailableListener highResListener = new android.media.ImageReader.OnImageAvailableListener() {
        @Override // android.media.ImageReader.OnImageAvailableListener
        public void onImageAvailable(android.media.ImageReader reader) {
            android.media.Image image = null;
            try {
                image = reader.acquireNextImage();
                java.nio.ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);
                com.instinct.videorecorder.MainActivity.this.savePhoto(data, image.getWidth(), image.getHeight());
            } catch (java.lang.Throwable th) {
                android.util.Log.w(TAG, "large photo save failed", th);
                // Not counted as a lost photo: the same press still gets an ordinary one, and the
                // stage is counted so his report can name it.
                com.instinct.videorecorder.MainActivity.this.failLargeSave++;
                com.instinct.videorecorder.MainActivity.this.lastFailStage = "large still save";
                com.instinct.videorecorder.MainActivity.this.highResAdvance("the large photo could not be saved: " + th);
            } finally {
                if (image != null) {
                    try {
                        image.close();
                    } catch (java.lang.RuntimeException e) {
                    }
                }
                com.instinct.videorecorder.MainActivity.this.highResPending = false;
                com.instinct.videorecorder.MainActivity.this.closeHighResReader();
                com.instinct.videorecorder.MainActivity.this.ui.post(new java.lang.Runnable() {
                    @Override // java.lang.Runnable
                    public void run() {
                        com.instinct.videorecorder.MainActivity.this.createSession(false);
                    }
                });
            }
        }
    };

    private void closeHighResReader() {
        android.media.ImageReader reader = this.highResReader;
        if (reader != null) {
            try {
                reader.close();
            } catch (java.lang.RuntimeException e) {
            }
            this.highResReader = null;
        }
    }

    private final android.media.ImageReader.OnImageAvailableListener photoListener = new android.media.ImageReader.OnImageAvailableListener() {
        @Override // android.media.ImageReader.OnImageAvailableListener
        public void onImageAvailable(android.media.ImageReader imageReader) {
            android.media.Image image = null;
            try {
                image = imageReader.acquireNextImage();
                java.nio.ByteBuffer buffer = image.getPlanes()[0].getBuffer();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);
                com.instinct.videorecorder.MainActivity.this.savePhoto(data, image.getWidth(), image.getHeight());
            } catch (java.lang.Throwable th) {
                android.util.Log.w(TAG, "photo save failed", th);
                com.instinct.videorecorder.MainActivity.this.photoLost("ordinary save", "The photo could not be saved.");
            } finally {
                if (image != null) {
                    try {
                        image.close();
                    } catch (java.lang.RuntimeException e) {
                    }
                }
            }
        }
    };

    /** Writes the still with a name he can understand, and puts it in the phone's gallery. */
    private void savePhoto(byte[] data, int width, int height) {
        java.lang.String stamp = new java.text.SimpleDateFormat("d MMM yyyy h-mm-ss a", java.util.Locale.US).format(new java.util.Date());
        java.lang.String name = "Photo " + stamp + ".jpg";
        java.io.File dir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES);
        if (dir == null) {
            dir = new java.io.File(getFilesDir(), "Pictures");
        }
        if (!dir.exists()) {
            dir.mkdirs();
        }
        java.io.File file = new java.io.File(dir, name);
        int n = 2;
        while (file.exists()) {
            file = new java.io.File(dir, "Photo " + stamp + " (" + n + ").jpg");
            n++;
        }
        java.io.FileOutputStream out = null;
        try {
            out = new java.io.FileOutputStream(file);
            out.write(data);
            out.flush();
        } catch (java.lang.Throwable th) {
            if (out != null) {
                try {
                    out.close();
                } catch (java.io.IOException e) {
                }
            }
            photoLost("file write", "The photo could not be saved.");
            return;
        }
        try {
            out.close();
        } catch (java.io.IOException e2) {
        }
        this.lastPhotoName = name;
        this.lastPhotoFile = file;
        this.lastPhotoDims = width + "x" + height + ", " + data.length + " bytes";
        // The photo is on disk now, so the result line is set here and not at the end of the
        // method: the analysis below reads a twelve megapixel still and anything that throws in
        // it used to leave the panel saying "No photo yet" while the file sat in the gallery.
        this.lastShotText = com.instinct.videorecorder.Lang.tr("Photo result. Photo taken.");
        this.photoResultWrites++;
        final java.lang.String quickText = this.lastShotText;
        this.ui.post(new java.lang.Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                com.instinct.videorecorder.MainActivity.this.showShotResult(quickText);
            }
        });
        java.lang.String problems = "";
        try {
            problems = checkPhoto(file);
        } catch (java.lang.Throwable thCheck) {
            this.photoResultFaults++;
            logEvent("the photo check threw, the result line is still set: " + thCheck);
            problems = "";
        }
        try {
            java.lang.String fact = name + ": at the shot the box was centred " + this.shotCxPct + "% across and " + this.shotCyPct + "% down on frame #" + this.shotFrameNo + ", so across " + pct(this.lastShotDx) + " of width, down " + pct(this.lastShotDy) + " of height, " + this.photoNumbers;
            if (problems.length() > 0) {
                fact = fact + ", said: " + problems;
            }
            this.photoFacts.add(fact);
            while (this.photoFacts.size() > 10) {
                this.photoFacts.remove(0);
            }
        } catch (java.lang.Throwable thFact) {
            this.photoResultFaults++;
            logEvent("the photo fact line failed: " + thFact);
        }
        this.photosTaken++;
        this.photoBusy = false;
        this.captureRetryArmed = false;
        // The click has already said it happened. The voice only ever speaks a problem.
        // This runs on the camera's own thread, and say() touches the on-screen status line, which
        // throws off the UI thread. That throw was swallowing the rest of this method, which is why
        // the result line kept the short text he saw. It is posted to the UI thread now.
        final java.lang.String spoken = com.instinct.videorecorder.Lang.tr("Photo taken.") + (problems.length() > 0 ? " " + problems : "");
        this.ui.post(new java.lang.Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                try {
                    com.instinct.videorecorder.MainActivity.this.say(spoken);
                } catch (java.lang.Throwable thSay) {
                    com.instinct.videorecorder.MainActivity.this.photoResultFaults++;
                    com.instinct.videorecorder.MainActivity.this.logEvent("the spoken photo line failed: " + thSay);
                }
            }
        });
        java.lang.String onScreen = this.lastShotText;
        try {
            onScreen = shotResultText(problems);
        } catch (java.lang.Throwable thText) {
            this.photoResultFaults++;
            logEvent("the result text threw, keeping the short one: " + thText);
            onScreen = this.lastShotText;
        }
        this.lastShotText = onScreen;
        final java.lang.String finalScreen = onScreen;
        this.ui.post(new java.lang.Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                showShotResult(finalScreen);
            }
        });
        logEvent("photo kept in the app " + file.getAbsolutePath() + " " + width + "x" + height + " " + data.length + " bytes");
    }

    /**
     * What the still itself says about whether it is worth keeping.
     *
     * He cannot look at the photo afterwards, so the app looks: is the frame empty (black, a
     * covered lens, or too dark), is it washed out, where is the light coming from, was his head
     * turned or tilted, was anyone else in it, was he too close or too far. Sharpness is measured
     * and put in the report only: no spoken verdict until his own photos set the threshold.
     *
     * @return the spoken problem line, empty when nothing failed.
     */
    /**
     * Decodes the saved still the right way up.
     *
     * decodeFile ignores the EXIF orientation tag, so a still from this camera comes back lying
     * on its side while the guidance frame is upright. That is why the face was never found in
     * the photo: the detector was being shown a sideways image. The EXIF turn is applied here,
     * and if the still is still the wrong way round for the frame the guidance judges, the
     * quarter turn the frame implies is applied too.
     */
    private android.graphics.Bitmap decodeStillUpright(java.io.File file, int sample) {
        android.graphics.Bitmap bmp = null;
        try {
            android.graphics.BitmapFactory.Options opts = new android.graphics.BitmapFactory.Options();
            opts.inSampleSize = sample;
            opts.inPreferredConfig = android.graphics.Bitmap.Config.ARGB_8888;
            bmp = android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
        } catch (java.lang.Throwable th) {
            return null;
        }
        if (bmp == null) {
            return null;
        }
        int deg = 0;
        try {
            android.media.ExifInterface exif = new android.media.ExifInterface(file.getAbsolutePath());
            int o = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, 1);
            if (o == 6) {
                deg = 90;
            } else if (o == 3) {
                deg = 180;
            } else if (o == 8) {
                deg = 270;
            }
        } catch (java.lang.Throwable thExif) {
        }
        android.graphics.Bitmap turned = deg == 0 ? bmp : rotateBitmap(bmp, deg);
        this.stillTurnUsed = deg;
        // The frame the guidance judges is portrait on this phone. A still that comes back
        // landscape cannot match it, so it is quarter turned the way the sensor says.
        if (turned.getWidth() > turned.getHeight() && this.previewHeight > this.previewWidth) {
            int extra = this.sensorOrientation == 270 ? 90 : 270;
            android.graphics.Bitmap again = rotateBitmap(turned, extra);
            if (again != null) {
                turned = again;
                this.stillTurnUsed = (this.stillTurnUsed + extra) % 360;
            }
        }
        return turned;
    }

    private static android.graphics.Bitmap rotateBitmap(android.graphics.Bitmap src, int deg) {
        try {
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.postRotate(deg);
            android.graphics.Bitmap out = android.graphics.Bitmap.createBitmap(src, 0, 0, src.getWidth(), src.getHeight(), m, true);
            if (out != src) {
                src.recycle();
            }
            return out;
        } catch (java.lang.Throwable th) {
            return src;
        }
    }

    private java.lang.String checkPhoto(java.io.File file) {
        this.photoNumbers = "unreadable";
        this.shotFaceInStill = false;
        try {
            android.graphics.BitmapFactory.Options bounds = new android.graphics.BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            android.graphics.BitmapFactory.decodeFile(file.getAbsolutePath(), bounds);
            int fullW = bounds.outWidth;
            int sample = 1;
            while (fullW / sample > 640) {
                sample *= 2;
            }
            android.graphics.Bitmap bmp = decodeStillUpright(file, sample);
            if (bmp == null) {
                return "";
            }
            this.stillTurnUsed = 0;
            int bw = bmp.getWidth();
            int bh = bmp.getHeight();
            int[] px = new int[bw * bh];
            bmp.getPixels(px, 0, bw, 0, 0, bw, bh);
            android.graphics.Bitmap bmpForDetect = bmp;
            if (bw > 1024) {
                try {
                    bmpForDetect = android.graphics.Bitmap.createScaledBitmap(bmp, 1024, (int) (((double) bh) * 1024.0d / ((double) bw)), true);
                } catch (java.lang.Throwable thScale) {
                    bmpForDetect = bmp;
                }
            }


            long sum = 0L;
            long dark = 0L;
            long bright = 0L;
            for (int i = 0; i < px.length; i++) {
                int l = lumaOf(px[i]);
                sum += l;
                if (l < 10) {
                    dark++;
                }
                if (l > 250) {
                    bright++;
                }
            }
            int mean = (int) (sum / px.length);
            double darkFrac = ((double) dark) / px.length;
            double brightFrac = ((double) bright) / px.length;

            // Map his face from the frame the guidance judged onto the still. When the two have the
            // same shape it is a plain fraction. When the still is wider, it covers the same width
            // and only the middle band of the height, so the vertical mapping is scaled and
            // centred; that is what makes the light numbers land on his face.
            double boxX = this.shotBoxX;
            double boxY = this.shotBoxY;
            double boxW = this.shotBoxW;
            double boxH = this.shotBoxH;
            boolean stillPortrait = bh > bw;
            boolean framePortrait = this.previewHeight > this.previewWidth;
            if (stillPortrait != framePortrait) {
                // The still was written the other way round from the frame the guidance judged, so
                // the box has to be rotated onto it. 90 and 270 give the two possible ways.
                if (this.previewRotation == 90) {
                    double nx = 1.0d - (boxY + boxH);
                    double ny = boxX;
                    boxX = nx;
                    boxY = ny;
                } else {
                    double nx2 = boxY;
                    double ny2 = 1.0d - (boxX + boxW);
                    boxX = nx2;
                    boxY = ny2;
                }
                double nw = boxH;
                boxH = boxW;
                boxW = nw;
                this.mapUsed = "rotated onto a portrait still";
            } else {
                this.mapUsed = "plain";
            }
            double stillAspect = ((double) bw) / ((double) bh);
            double frameAspect = (this.previewHeight > 0) ? ((double) this.previewWidth) / ((double) this.previewHeight) : stillAspect;
            if (frameAspect > 0.0d && java.lang.Math.abs(stillAspect - frameAspect) > 0.01d * frameAspect) {
                double visibleHeight = frameAspect / stillAspect;
                if (visibleHeight > 1.0d) {
                    visibleHeight = 1.0d;
                }
                double top = (1.0d - visibleHeight) / 2.0d;
                boxY = (boxY - top) / visibleHeight;
                boxH = boxH / visibleHeight;
            }
            // If the live box was lost at the instant of the shot, the still is looked at by the
            // detector itself, on the decoded bitmap. His face can be plainly in the frame while the
            // live frame had dropped it, and the old code then told him no face was found and blamed
            // his framing.
            boolean stillFaceFound = false;
            if ((boxW <= 0.03d || boxH <= 0.03d) && this.mlkit != null) {
                try {
                    android.graphics.Bitmap forDetect = bmpForDetect;
                    if (forDetect != null) {
                        java.util.List<com.instinct.videorecorder.Tracker.Det> found = this.mlkit.detectBitmap(forDetect);
                        if (found != null && !found.isEmpty()) {
                            com.instinct.videorecorder.Tracker.Det best = found.get(0);
                            for (int fi = 1; fi < found.size(); fi++) {
                                if (found.get(fi).w * found.get(fi).h > best.w * best.h) {
                                    best = found.get(fi);
                                }
                            }
                            boxX = best.x;
                            boxY = best.y;
                            boxW = best.w;
                            boxH = best.h;
                            stillFaceFound = true;
                            this.mapUsed = "the detector found the face in the still itself, the live box was lost at the shot";
                            logEvent("face found in the still at turn " + this.stillTurnUsed + ": " + java.lang.Math.round(boxX * 100.0d) + "," + java.lang.Math.round(boxY * 100.0d) + " " + java.lang.Math.round(boxW * 100.0d) + "x" + java.lang.Math.round(boxH * 100.0d));
                        } else {
                            logEvent("the detector found no face in the still, turn " + this.stillTurnUsed);
                        }
                    }
                } catch (java.lang.Throwable thStillDet) {
                    logEvent("still face detection failed: " + thStillDet);
                }
            }
            boolean usableBox = boxW > 0.03d && boxH > 0.03d;
            int x0 = (int) (boxX * bw);
            int x1 = (int) ((boxX + boxW) * bw);
            int y0 = (int) (boxY * bh);
            int y1 = (int) ((boxY + boxH) * bh);
            x0 = java.lang.Math.max(1, java.lang.Math.min(bw - 2, x0));
            x1 = java.lang.Math.max(x0 + 1, java.lang.Math.min(bw - 1, x1));
            y0 = java.lang.Math.max(1, java.lang.Math.min(bh - 2, y0));
            y1 = java.lang.Math.max(y0 + 1, java.lang.Math.min(bh - 1, y1));

            long topSum = 0L;
            long topN = 0L;
            long bottomSum = 0L;
            long bottomN = 0L;
            long leftSum = 0L;
            long leftN = 0L;
            long rightSum = 0L;
            long rightN = 0L;
            long gradSum = 0L;
            long gradN = 0L;
            long faceSum = 0L;
            long faceN = 0L;
            int midY = (y0 + y1) / 2;
            int midX = (x0 + x1) / 2;
            for (int y = y0; y < y1; y += 2) {
                for (int x = x0; x < x1; x += 2) {
                    int l = lumaOf(px[(y * bw) + x]);
                    faceSum += l;
                    faceN++;
                    if (y < midY) {
                        topSum += l;
                        topN++;
                    } else {
                        bottomSum += l;
                        bottomN++;
                    }
                    if (x < midX) {
                        leftSum += l;
                        leftN++;
                    } else {
                        rightSum += l;
                        rightN++;
                    }
                    int lr = lumaOf(px[(y * bw) + x + 1]);
                    int ld = lumaOf(px[((y + 1) * bw) + x]);
                    gradSum += java.lang.Math.abs(lr - l) + java.lang.Math.abs(ld - l);
                    gradN++;
                }
            }
            // What is around his face, not only on it. A window behind him lifts the surround
            // while his own face stays in shadow: that is the backlit case the live segmenter
            // calls out, and until now the still never measured it at all.
            int padX = java.lang.Math.max(4, (x1 - x0) / 2);
            int padY = java.lang.Math.max(4, (y1 - y0) / 2);
            int rx0 = java.lang.Math.max(0, x0 - padX);
            int ry0 = java.lang.Math.max(0, y0 - padY);
            int rx1 = java.lang.Math.min(bw, x1 + padX);
            int ry1 = java.lang.Math.min(bh, y1 + padY);
            long ringSum = 0L;
            long ringN = 0L;
            long rLeftSum = 0L;
            long rLeftN = 0L;
            long rRightSum = 0L;
            long rRightN = 0L;
            long rTopSum = 0L;
            long rTopN = 0L;
            long rBottomSum = 0L;
            long rBottomN = 0L;
            int ringMidX = (rx0 + rx1) / 2;
            int ringMidY = (ry0 + ry1) / 2;
            for (int y = ry0; y < ry1; y += 2) {
                for (int x = rx0; x < rx1; x += 2) {
                    if (x >= x0 && x < x1 && y >= y0 && y < y1) {
                        continue;
                    }
                    int l = lumaOf(px[(y * bw) + x]);
                    ringSum += l;
                    ringN++;
                    if (x < ringMidX) {
                        rLeftSum += l;
                        rLeftN++;
                    } else {
                        rRightSum += l;
                        rRightN++;
                    }
                    if (y < ringMidY) {
                        rTopSum += l;
                        rTopN++;
                    } else {
                        rBottomSum += l;
                        rBottomN++;
                    }
                }
            }
            int ring = ringN > 0 ? (int) (ringSum / ringN) : mean;
            int ringLeft = rLeftN > 0 ? (int) (rLeftSum / rLeftN) : 0;
            int ringRight = rRightN > 0 ? (int) (rRightSum / rRightN) : 0;
            int ringTop = rTopN > 0 ? (int) (rTopSum / rTopN) : 0;
            int ringBottom = rBottomN > 0 ? (int) (rBottomSum / rBottomN) : 0;
            int top = topN > 0 ? (int) (topSum / topN) : 0;
            int bottom = bottomN > 0 ? (int) (bottomSum / bottomN) : 0;
            int left = leftN > 0 ? (int) (leftSum / leftN) : 0;
            int right = rightN > 0 ? (int) (rightSum / rightN) : 0;
            int sharp = gradN > 0 ? (int) (gradSum / gradN) : 0;
            boolean faceInStill = usableBox && faceN > 0;
            if (stillFaceFound) {
                this.stillDetectorFaces++;
            }
            this.shotFaceInStill = faceInStill;
            int faceMean = (usableBox && faceN > 0) ? (int) (faceSum / faceN) : -1;
            boolean edgeFace = boxX < 0.06d || boxY < 0.06d || (boxX + boxW) > 0.94d || (boxY + boxH) > 0.94d;
            int ringBright = java.lang.Math.max(java.lang.Math.max(ringLeft, ringRight), java.lang.Math.max(ringTop, ringBottom));
            // Two tests, because a window on one side is not the same shape of problem as a bright
            // room behind him.
            //
            // The average rule is the live segmenter's own (MpSeg): a surround over 80 and a face
            // more than 25 darker than it. It catches a face in shadow in front of a bright wall.
            //
            // It misses the ordinary case, a window on one side: the dark half of the room pulls the
            // ring average down toward the face. His own numbers were a surround of 132 against a
            // face of 112, with one side of the surround at 172, so the average gap was 20 and the
            // rule said no. The second test is the silhouette itself: a patch behind him far
            // brighter than his face. Forty points is a window, not a lamp, because a lamp to one
            // side lights the near cheek too, and that lifts the face average along with the ring.
            boolean backlitByAverage = usableBox && faceN > 0 && ringN > 30 && ring > 80 && (ring - faceMean) > 25;
            boolean backlitByPatch = usableBox && faceN > 0 && ringN > 30 && ringBright > 100 && (ringBright - faceMean) > 40;
            boolean stillBacklit = backlitByAverage || backlitByPatch;

            this.photoNumbers = "face light " + faceMean + " (live warning uses the same scale, on below 80 and off above 95), frame brightness " + mean + ", dark " + pct(darkFrac) + ", blown " + pct(brightFrac)
                    + ", face box light top " + top + " bottom " + bottom + " left " + left + " right " + right
                    + ", light around the face " + ring + " (left " + ringLeft + " right " + ringRight + " above " + ringTop + " below " + ringBottom + "), brightest patch around the face " + ringBright + " with a gap of " + (faceN > 0 ? (ringBright - faceMean) : -1) + " to the face, backlight from the still " + (stillBacklit ? "yes" : "no") + " (average rule " + (backlitByAverage ? "yes" : "no") + ", bright patch rule " + (backlitByPatch ? "yes" : "no") + ")"
                    + ", sharpness " + sharp + " (numbers only, no verdict yet)"
                    + ", the live detector found " + this.shotFaces + (this.shotFaces == 1 ? " face" : " faces") + " on the frame the photo was taken on, the photo itself is checked separately" + (edgeFace ? " one at the edge" : "")
                    + ", the live box at the shot sat at " + java.lang.Math.round((0.5d + this.lastShotDx) * 100.0d) + "% across in the live frame and the face in the still sits at " + java.lang.Math.round((boxX + (boxW / 2.0d)) * 100.0d) + "% across in the saved picture, so a mirror flip between the two would put them on opposite sides of 50"
                    + ", distance " + java.lang.Math.round(this.shotDistCm) + " cm"
                    + ", head yaw " + this.shotYaw + " pitch " + this.shotPitch + " roll " + this.shotRoll;

            java.lang.String problems = "";
            if (mean < 25 || darkFrac > 0.85d) {
                problems = com.instinct.videorecorder.Lang.tr("The photo is almost black. Something may be covering the camera, or it is too dark.");
            } else if (!faceInStill) {
                // Different fact, different words. A missing face says nothing about the light.
                problems = com.instinct.videorecorder.Lang.tr("No face was found in the photo, so the light on your face could not be checked. Take it again with your face in the middle of the picture.");
            } else if (faceMean < 80 && this.shotLiveLuma > 95) {
                // The still and the live frame disagree about the same face, so the region was not
                // measured where it should be. Say nothing about the light rather than mislead him.
                this.photoNumbers = this.photoNumbers + ", still and live disagreed on the face light so no verdict was given";
            } else if (faceMean < 80) {
                // The same 80 and 95 lines the live dark warning uses, measured on his face in the
                // still rather than on the whole frame, where one bright window lifts the average.
                problems = com.instinct.videorecorder.Lang.tr("The photo is too dark. Your face is barely lit. Turn on a light, or move near a window.");
            } else if (brightFrac > 0.45d) {
                problems = com.instinct.videorecorder.Lang.tr("The photo is washed out. The light is too strong.");
            } else {
                // Both axes, always named. "From the side" is useless to a blind user.
                java.lang.StringBuilder light = new java.lang.StringBuilder();
                java.lang.StringBuilder advice = new java.lang.StringBuilder();
                boolean backlit = stillBacklit || this.shotBacklit;
                if (backlit) {
                    // Behind him is the fact that matters, and it wins over which side of his own
                    // face is brighter. He asked for the way to go, not the fact alone: turning to
                    // the side the light is on is what puts it in front of him. The picture is not
                    // mirrored, so a brighter picture-left side is light on his right, and he turns
                    // to his right. When the two sides are too close to call, no side is invented.
                    if (ringRight - ringLeft > 25) {
                        light.append(com.instinct.videorecorder.Lang.tr("The bright light is on your left. Turn to your left."));
                    } else if (ringLeft - ringRight > 25) {
                        light.append(com.instinct.videorecorder.Lang.tr("The bright light is on your right. Turn to your right."));
                    } else {
                        light.append(com.instinct.videorecorder.Lang.tr("The light is behind you. Turn around so the light is in front of you."));
                    }
                } else if (top - bottom > 22) {
                    light.append(com.instinct.videorecorder.Lang.tr("The light is above you, on your forehead."));
                    advice.append(com.instinct.videorecorder.Lang.tr("Tilt the phone down a little, or step back."));
                } else if (bottom - top > 22) {
                    light.append(com.instinct.videorecorder.Lang.tr("The light is below you, under your chin."));
                    advice.append(com.instinct.videorecorder.Lang.tr("Raise the phone a little."));
                }
                if (!backlit && right - left > 25) {
                    // The saved photo is not mirrored, so a brighter right side is light on his left.
                    light.append(light.length() > 0 ? " " : "").append(com.instinct.videorecorder.Lang.tr("The light is coming from your left."));
                    advice.append(advice.length() > 0 ? " " : "").append(com.instinct.videorecorder.Lang.tr("Turn a little to your left."));
                } else if (!backlit && left - right > 25) {
                    light.append(light.length() > 0 ? " " : "").append(com.instinct.videorecorder.Lang.tr("The light is coming from your right."));
                    advice.append(advice.length() > 0 ? " " : "").append(com.instinct.videorecorder.Lang.tr("Turn a little to your right."));
                }
                // The backlight case is handled above, before the side and top clauses, so the
                // advice can never say "turn a little" when the window is behind him.
                this.lastLightWords = light.toString();
                if (light.length() > 0) {
                    problems = light.toString() + " " + advice.toString();
                }
            }
            java.lang.String extra = "";
            if (this.shotYaw != 0 || this.shotPitch != 0) {
                extra = com.instinct.videorecorder.Lang.tr("Your head was turned at the shot.");
            } else if (this.shotRoll == 1) {
                extra = com.instinct.videorecorder.Lang.tr("Your head was tilted at the shot.");
            }
            if (this.shotFaces > 1) {
                extra = extra + (extra.length() > 0 ? " " : "") + com.instinct.videorecorder.Lang.tr("There was more than one person in the picture.");
            }
            if (problems.length() == 0) {
                problems = extra;
            } else if (extra.length() > 0) {
                problems = problems + " " + extra;
            }
            return problems;
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "photo check failed", th);
            this.photoNumbers = "check failed: " + th;
            return "";
        }
    }

    /**
     * Ends the silence after a shot on his own terms.
     *
     * The quiet after a photo was leaving him stranded: getting back to the centre is exactly what
     * the guidance is for, so waiting to be centred before it speaks again is a closed loop. His
     * press breaks it. The guidance then runs exactly as it did before the first photo: same lines,
     * same rules, same tones.
     */
    public void resumeGuidance() {
        say(com.instinct.videorecorder.Lang.tr("Guidance back on."));
        this.ui.postDelayed(new java.lang.Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                com.instinct.videorecorder.MainActivity.this.photoQuiet = false;
                com.instinct.videorecorder.MainActivity.this.spokenKey = "";
                com.instinct.videorecorder.MainActivity.this.pendingKey = "";
                com.instinct.videorecorder.MainActivity.this.lastGuideAt = 0L;
                com.instinct.videorecorder.MainActivity.this.lastVerdictKey = null;
                com.instinct.videorecorder.MainActivity.this.logEvent("guidance resumed by his press");
            }
        }, 1200L);
    }

    /** Everything the app said at the click, plus where he was, as one readable block. */
    private java.lang.String shotResultText(java.lang.String problems) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        sb.append(com.instinct.videorecorder.Lang.tr("Photo result. "));
        // Where the face was, how far away, and the face count are only said when the still
        // actually had a face in it. Saying "Face 3.6% left of centre" and "no face was found"
        // in one breath is the contradiction he reported.
        if (this.shotFaceInStill) {
            if (java.lang.Math.abs(this.lastShotDx) < 0.01d) {
                sb.append(com.instinct.videorecorder.Lang.tr("Face in the centre. "));
            } else {
                sb.append(com.instinct.videorecorder.Lang.tr("Face ")).append(unsignedPct(java.lang.Math.abs(this.lastShotDx)))
                  .append(com.instinct.videorecorder.Lang.tr(this.lastShotDx > 0.0d ? " right of centre. " : " left of centre. "));
            }
            if (java.lang.Math.abs(this.lastShotDy) >= 0.01d) {
                sb.append(com.instinct.videorecorder.Lang.tr("Head ")).append(unsignedPct(java.lang.Math.abs(this.lastShotDy)))
                  .append(com.instinct.videorecorder.Lang.tr(this.lastShotDy > 0.0d ? " below the middle. " : " above the middle. "));
            }
            if (this.shotDistCm > 0.0d) {
                sb.append(com.instinct.videorecorder.Lang.tr("Face distance ")).append(java.lang.Math.round(this.shotDistCm)).append(com.instinct.videorecorder.Lang.tr(" centimetres.")).append(" ");
            }
        }
        // The live count can be zero on a frame while the still has his face in it. The
        // missing-face sentence belongs to the still's own check and nowhere else, so it can
        // never share a line with a light verdict.
        if (this.shotFaceInStill && this.shotFaces > 0) {
            sb.append(com.instinct.videorecorder.Lang.tr("Faces ")).append(this.shotFaces).append(". ");
        }
        if (problems.length() > 0) {
            sb.append(problems);
        } else {
            sb.append(com.instinct.videorecorder.Lang.tr("No problem found."));
        }
        return sb.toString();
    }

    /** Puts the text on screen without announcing it: it is read when he goes to it. */
    private void showShotResult(java.lang.String text) {
        try {
            if (this.shotResultView == null) {
                return;
            }
            this.shotResultView.setText(text);
            this.shotResultView.setContentDescription(text);
            this.shotResultView.setVisibility(0);
        } catch (java.lang.Throwable th) {
        }
    }

    private static int lumaOf(int pixel) {
        return ((((pixel >> 16) & 255) * 77) + (((pixel >> 8) & 255) * 150) + ((pixel & 255) * 29)) >> 8;
    }

    /** He decides when a photo reaches the phone's gallery. Nothing goes there on its own. */
    public void saveLastPhoto() {
        java.io.File file = this.lastPhotoFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no photo to save."));
            return;
        }
        java.lang.String name = file.getName();
        boolean ok = copyPhotoToGallery(file, name);
        say(com.instinct.videorecorder.Lang.tr(ok ? "Photo saved to your phone." : "The photo could not be saved."));
        logEvent("photo saved to gallery: " + name + " " + ok);
    }

    public void deleteLastPhoto() {
        java.io.File file = this.lastPhotoFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no photo to delete."));
            return;
        }
        boolean ok = file.delete();
        if (ok) {
            this.lastPhotoFile = null;
            this.lastPhotoName = null;
        }
        say(com.instinct.videorecorder.Lang.tr(ok ? "Photo deleted." : "The photo could not be deleted."));
        logEvent("photo deleted: " + ok);
    }

    /**
     * He names the photo before it goes anywhere, so the friends he sends it to know what it is
     * of. The name travels with the file into the gallery and into the share.
     */
    public void nameLastPhoto() {
        final java.io.File file = this.lastPhotoFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no photo to name."));
            return;
        }
        try {
            final android.widget.EditText input = new android.widget.EditText(this);
            input.setHint(com.instinct.videorecorder.Lang.tr("What is this photo of?"));
            input.setContentDescription(com.instinct.videorecorder.Lang.tr("What is this photo of?"));
            input.setTextSize(20.0f);
            new android.app.AlertDialog.Builder(this)
                    .setTitle(com.instinct.videorecorder.Lang.tr("Name this photo"))
                    .setView(input)
                    .setPositiveButton(com.instinct.videorecorder.Lang.tr("Save the name"), new android.content.DialogInterface.OnClickListener() {
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(android.content.DialogInterface dialogInterface, int i) {
                            java.lang.String wanted = input.getText() == null ? "" : input.getText().toString().trim();
                            applyPhotoName(wanted);
                        }
                    })
                    .setNegativeButton(com.instinct.videorecorder.Lang.tr("Cancel"), (android.content.DialogInterface.OnClickListener) null)
                    .show();
            say(com.instinct.videorecorder.Lang.tr("Type a name for the photo, then press Save the name."));
        } catch (java.lang.Throwable th) {
            logEvent("name dialog failed: " + th);
            say(com.instinct.videorecorder.Lang.tr("The name box could not open."));
        }
    }

    private void applyPhotoName(java.lang.String wanted) {
        java.io.File file = this.lastPhotoFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no photo to name."));
            return;
        }
        java.lang.String cleaned = wanted.replaceAll("[\\\\/:*?\"<>|]", " ").trim();
        if (cleaned.length() > 40) {
            cleaned = cleaned.substring(0, 40).trim();
        }
        if (cleaned.length() == 0) {
            say(com.instinct.videorecorder.Lang.tr("The name was empty, so the photo keeps its number."));
            return;
        }
        java.io.File target = new java.io.File(file.getParentFile(), cleaned + ".jpg");
        int n = 2;
        while (target.exists() && !target.equals(file)) {
            target = new java.io.File(file.getParentFile(), cleaned + " " + n + ".jpg");
            n++;
        }
        if (target.equals(file)) {
            say(com.instinct.videorecorder.Lang.tr("The photo is already called ") + cleaned + ".");
            return;
        }
        if (file.renameTo(target)) {
            this.lastPhotoFile = target;
            this.lastPhotoName = target.getName();
            say(com.instinct.videorecorder.Lang.tr("Photo named ") + cleaned + ".");
            logEvent("photo renamed to " + target.getName());
        } else {
            say(com.instinct.videorecorder.Lang.tr("The photo could not be renamed."));
        }
    }

    /** Shares the unsaved photo straight out of the app. Nothing is added to the gallery. */
    public void shareLastPhoto() {
        java.io.File file = this.lastPhotoFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no photo to share."));
            return;
        }
        shareFile(file, "image/jpeg", com.instinct.videorecorder.Lang.tr("Share photo"));
    }

    /** Shares the finished recording straight out of the app, without saving it first. */
    public void shareLastRecording() {
        java.io.File file = this.currentFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no recording to share."));
            return;
        }
        shareFile(file, "video/mp4", com.instinct.videorecorder.Lang.tr("Share the last recording"));
    }

    /**
     * Sends a share straight at Telegram, skipping Android's chooser.
     *
     * He sends the report from Telegram, so the chooser is one step he does not need. If Telegram
     * is not installed the intent throws and the caller falls back to the normal chooser.
     *
     * @return true when Telegram was opened.
     */
    private boolean shareToTelegram(android.content.Intent intent) {
        try {
            android.content.Intent direct = new android.content.Intent(intent);
            direct.setPackage("org.telegram.messenger");
            direct.addFlags(268435456);
            startActivity(direct);
            this.telegramShares++;
            logEvent("share went straight to Telegram");
            return true;
        } catch (java.lang.Throwable th) {
            logEvent("Telegram was not available for the share, using the chooser: " + th);
            return false;
        }
    }

    private void shareFile(java.io.File file, java.lang.String mime, java.lang.String title) {
        try {
            android.net.Uri uri = com.instinct.videorecorder.ShareProvider.uriFor(file, mime);
            android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
            intent.setType(mime);
            intent.putExtra("android.intent.extra.STREAM", uri);
            intent.addFlags(1);
            startActivity(android.content.Intent.createChooser(intent, title));
            say(com.instinct.videorecorder.Lang.tr("Choose where to share it."));
            logEvent("share opened for " + file.getAbsolutePath());
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "share failed", th);
            say(com.instinct.videorecorder.Lang.tr("Sharing did not open."));
        }
    }

    private boolean copyPhotoToGallery(java.io.File file, java.lang.String name) {
        java.io.FileInputStream in = null;
        android.net.Uri uri = null;
        try {
            android.content.ContentValues values = new android.content.ContentValues();
            values.put("_display_name", name);
            values.put("mime_type", "image/jpeg");
            values.put("relative_path", android.os.Environment.DIRECTORY_PICTURES + "/VideoRecorder");
            uri = getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (uri == null) {
                return false;
            }
            in = new java.io.FileInputStream(file);
            java.io.OutputStream out = getContentResolver().openOutputStream(uri);
            byte[] buffer = new byte[8192];
            while (true) {
                int read = in.read(buffer);
                if (read <= 0) {
                    break;
                }
                out.write(buffer, 0, read);
            }
            out.flush();
            out.close();
            in.close();
            in = null;
            return true;
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "gallery copy failed", th);
            if (uri != null) {
                try {
                    getContentResolver().delete(uri, null, null);
                } catch (java.lang.Throwable th2) {
                }
            }
            return false;
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (java.io.IOException e) {
                }
            }
        }
    }

    /**
     * Loud mode: hold the phone's media volume at its maximum while the app is open, so the
     * guidance and the tones carry in a noisy room. The level he had is put back when he leaves
     * the app or turns it off, and the report says when it is holding the volume up.
     */
    /** The phone's own tilt, so the app can stop him photographing the ceiling. */
    private void startTilt() {
        try {
            if (this.sensorManager != null) {
                return;
            }
            this.sensorManager = (android.hardware.SensorManager) getSystemService("sensor");
            if (this.sensorManager == null) {
                return;
            }
            android.hardware.Sensor sensor = this.sensorManager.getDefaultSensor(1);
            if (sensor == null) {
                return;
            }
            this.sensorManager.registerListener(new android.hardware.SensorEventListener() {
                @Override // android.hardware.SensorEventListener
                public void onSensorChanged(android.hardware.SensorEvent event) {
                    float x = event.values[0];
                    float y = event.values[1];
                    float z = event.values[2];
                    double roll = java.lang.Math.atan2(x, java.lang.Math.sqrt((y * y) + (z * z))) * 180.0d / java.lang.Math.PI;
                    com.instinct.videorecorder.MainActivity.this.deviceRoll = (float) roll;
                    com.instinct.videorecorder.MainActivity.this.deviceRollKnown = true;
                }

                @Override // android.hardware.SensorEventListener
                public void onAccuracyChanged(android.hardware.Sensor sensor2, int accuracy) {
                }
            }, sensor, 200000);
        } catch (java.lang.Throwable th) {
            logEvent("tilt sensor failed: " + th);
        }
    }

    /** Speaks once per tilt episode, and only while the camera is actually seeing him. */
    private void checkTilt(long now) {
        if (!this.deviceRollKnown) {
            return;
        }
        float roll = java.lang.Math.abs(this.deviceRoll);
        if (roll > 14.0f) {
            if (this.tiltBadSince == 0L) {
                this.tiltBadSince = now;
            }
            if (this.tiltState == 0 && now - this.tiltBadSince > 2000L && this.lastFrameMs != 0 && now - this.lastFrameMs < 3000L) {
                this.tiltState = 1;
                speak(com.instinct.videorecorder.Lang.tr("The phone is tilted. Hold it level."), true);
                logEvent("tilt warning at " + java.lang.Math.round(this.deviceRoll) + " degrees");
            }
            return;
        }
        this.tiltBadSince = 0L;
        if (roll < 7.0f) {
            this.tiltState = 0;
        }
    }

    private void applyLoud() {
        try {
            android.media.AudioManager audio = (android.media.AudioManager) getSystemService("audio");
            if (audio == null) {
                return;
            }
            int max = audio.getStreamMaxVolume(3);
            if (this.loudMode) {
                if (this.savedMusicVolume < 0) {
                    this.savedMusicVolume = audio.getStreamVolume(3);
                }
                if (audio.getStreamVolume(3) < max) {
                    audio.setStreamVolume(3, max, 0);
                }
            } else if (this.savedMusicVolume >= 0) {
                audio.setStreamVolume(3, this.savedMusicVolume, 0);
                this.savedMusicVolume = -1;
            }
        } catch (java.lang.Throwable th) {
            logEvent("loud mode failed: " + th);
        }
    }

    /** Counts, frame by frame, how much of the take his face was actually in. */
    private void noteTakeFrame(boolean faceInFrame, long now) {
        long delta = this.recLastTick == 0L ? 0L : now - this.recLastTick;
        this.recLastTick = now;
        if (delta <= 0L || delta > 1500L) {
            return;
        }
        this.recTotalMs += delta;
        if (faceInFrame) {
            this.recFaceMs += delta;
            if (this.recOutStart != 0L) {
                this.recOutSegments.add(new long[]{this.recOutStart, now});
                this.recOutStart = 0L;
            }
        } else {
            this.recOutMs += delta;
            if (this.recOutStart == 0L) {
                this.recOutStart = now;
            }
        }
    }

    /**
     * How the take actually went, in his words, because he cannot watch his own video.
     * Silence when the whole take was fine: the take-length line has already said the rest.
     */
    private java.lang.String finishTakeFrames() {
        long total = this.recTotalMs;
        long faceMs = this.recFaceMs;
        long outMs = this.recOutMs;
        java.util.ArrayList<long[]> segments = new java.util.ArrayList<>(this.recOutSegments);
        if (this.recOutStart != 0L) {
            segments.add(new long[]{this.recOutStart, android.os.SystemClock.uptimeMillis()});
        }
        this.recTotalMs = 0L;
        this.recFaceMs = 0L;
        this.recOutMs = 0L;
        this.recLastTick = 0L;
        this.recOutStart = 0L;
        this.recOutSegments.clear();
        if (total < 3000L) {
            return "";
        }
        java.lang.String line;
        if (outMs < total / 50L) {
            line = com.instinct.videorecorder.Lang.tr("You were in frame the whole time.");
        } else {
            line = com.instinct.videorecorder.Lang.tr("You were out of frame for ") + java.lang.Math.round(outMs / 1000.0d) + com.instinct.videorecorder.Lang.tr(" seconds.");
            int shown = 0;
            for (int i = 0; i < segments.size() && shown < 2; i++) {
                long[] seg = segments.get(i);
                if (seg[1] - seg[0] < 1000L) {
                    continue;
                }
                long startMs = seg[0] - (this.recStartedAtShown == 0L ? 0L : 0L);
                line = line + " " + com.instinct.videorecorder.Lang.tr("Between ") + clockWords(seg[0]) + com.instinct.videorecorder.Lang.tr(" and ") + clockWords(seg[1]) + ".";
                shown++;
            }
        }
        this.lastTakeFrames = line;
        logEvent("take frames: total " + total + " ms, face " + faceMs + " ms, out " + outMs + " ms, segments " + segments.size());
        return line;
    }

    private long recStartedAtShown;

    /** A time inside the take, counted from the start of the take, as 0:34. */
    private java.lang.String clockWords(long at) {
        long start = this.recStartedAtShown;
        if (start == 0L) {
            start = at;
        }
        long ms = java.lang.Math.max(0L, at - start);
        long secs = ms / 1000L;
        return (secs / 60L) + ":" + (secs % 60L < 10L ? "0" : "") + (secs % 60L);
    }

    /**
     * True when his face sits within about one per cent of the centred boundary, where a spoken
     * line would only be replaced a moment later.
     */
    private boolean nearBoundary() {
        double acrossGap = java.lang.Math.abs(java.lang.Math.abs(this.curDx) - com.instinct.videorecorder.Guide.DEAD_X);
        double downGap = java.lang.Math.abs(java.lang.Math.abs(this.curDy) - com.instinct.videorecorder.Guide.DEAD_Y);
        return acrossGap < 0.01d || downGap < 0.01d;
    }

    /** A small signed percentage, for the report only. */
    private static java.lang.String unsignedPct(double fraction) {
        return java.lang.Math.round(java.lang.Math.abs(fraction) * 1000.0d) / 10.0d + "%";
    }

    private static java.lang.String pct(double fraction) {
        java.lang.String sign = fraction < 0.0d ? "-" : "+";
        return sign + java.lang.Math.round(java.lang.Math.abs(fraction) * 1000.0d) / 10.0d + "%";
    }

    /**
     * The shutter. A real click, on the media stream at full level, so the phone's silent or
     * vibrate mode does not swallow it and it cannot be mistaken for one of the guidance tones.
     * It is the sound that tells him the photo happened, so it plays at the capture, and it plays
     * only when a capture was actually issued.
     */
    private void playShutter() {
        try {
            if (this.shutterId <= 0) {
                loadShutter();
            }
            if (this.shutterId > 0 && this.soundPool != null) {
                this.soundPool.play(this.shutterId, 1.0f, 1.0f, 1, 0, 1.0f);
            }
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "shutter click failed", th);
        }
    }

    private void loadShutter() {
        try {
            java.io.File file = new java.io.File(getFilesDir(), "shutter.wav");
            if (!file.exists() || file.length() == 0L) {
                java.io.InputStream in = getAssets().open("shutter.wav");
                java.io.FileOutputStream out = new java.io.FileOutputStream(file);
                byte[] buffer = new byte[8192];
                while (true) {
                    int read = in.read(buffer);
                    if (read <= 0) {
                        break;
                    }
                    out.write(buffer, 0, read);
                }
                out.close();
                in.close();
            }
            if (this.soundPool == null) {
                android.media.AudioAttributes attributes = soundAttributes();
                this.soundPool = new android.media.SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attributes).build();
            }
            this.shutterId = this.soundPool.load(file.getAbsolutePath(), 1);
        } catch (java.lang.Throwable th) {
            this.shutterId = -1;
            logEvent("shutter sound could not be loaded: " + th);
        }
    }

    private void closeReader() {
        android.media.ImageReader imageReader = this.reader;
        if (imageReader != null) {
            try {
                imageReader.close();
            } catch (java.lang.RuntimeException e) {
            }
            this.reader = null;
        }
        closePhotoReader();
    }

    private void releaseCamera() {
        try {
            getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } catch (java.lang.Throwable th0) {
        }
        android.hardware.camera2.CameraCaptureSession cameraCaptureSession = this.session;
        if (cameraCaptureSession != null) {
            try {
                cameraCaptureSession.close();
            } catch (java.lang.RuntimeException e) {
            }
            this.session = null;
        }
        this.sessionReady = false;
        android.hardware.camera2.CameraDevice cameraDevice = this.cameraDevice;
        if (cameraDevice != null) {
            try {
                cameraDevice.close();
            } catch (java.lang.RuntimeException e2) {
            }
            this.cameraDevice = null;
        }
        closeReader();
        this.cameraOpen = false;
        this.lastVerdictText = null;
        this.prevText = null;
        updateUi();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(android.view.SurfaceHolder surfaceHolder) {
        this.surfaceReady = true;
        openCamera();
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(android.view.SurfaceHolder surfaceHolder, int i, int i2, int i3) {
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(android.view.SurfaceHolder surfaceHolder) {
        this.surfaceReady = false;
        releaseCamera();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleFrame(byte[] bArr, final int i, final int i2) {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        long cameraInterval = this.prevFrameArrivalMs == 0L ? 0L : uptimeMillis - this.prevFrameArrivalMs;
        this.prevFrameArrivalMs = uptimeMillis;
        this.lastFrameMs = uptimeMillis;
        long[] jArr = this.frameTimes;
        int i3 = this.frameTimeIdx;
        jArr[i3 % jArr.length] = uptimeMillis;
        this.frameTimeIdx = i3 + 1;
        this.framesTotal++;
        if (this.detectBusy || this.cameraDevice == null) {
            if (this.cameraDevice != null) {
                this.busyDrops++;
            }
            return;
        }
        long uptimeMillis2 = android.os.SystemClock.uptimeMillis();
        long sinceLast = this.lastDetectAt == 0L ? 1000L : uptimeMillis2 - this.lastDetectAt;
        if (sinceLast > this.longestGapMs && this.lastDetectAt != 0L) {
            this.longestGapMs = sinceLast;
            this.worstGapCameraMs = cameraInterval;
        }
        double rateNow = analyseRate(uptimeMillis2);
        // He asked for the loop to keep running at the detector's own speed while a face is
        // tracked: about fifteen analyses a second instead of eight, and he accepted the heat and
        // the battery cost of that in so many words. The 120 ms gap stays as the fallback when
        // there is no track to keep, so an idle camera does not burn power for nothing. Nothing
        // else changes: every analysed frame still runs the detector and still recomputes the
        // guidance and the tone, so the no-face rule and the instant stop are untouched.
        long minGap = this.tracker.isLocked() ? 60L : (rateNow < 6.5d ? 60L : 120L);
        this.lastMinGapMs = minGap;
        if (sinceLast < minGap) {
            this.gapDrops++;
            return;
        }
        this.lastDetectAt = uptimeMillis2;
        this.detectBusy = true;
        final int i4 = this.previewRotation;
        final byte[] bArr2 = spareFrame(bArr);
        try {
            this.detectPool.execute(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.24
            @Override // java.lang.Runnable
            public void run() {
                long startedAt = com.instinct.videorecorder.MainActivity.this.noteTaskStart(uptimeMillis2);
                try {
                    com.instinct.videorecorder.MainActivity.this.analyseFrame(bArr2, i, i2, i4);
                } finally {
                    com.instinct.videorecorder.MainActivity.this.noteTaskEnd(startedAt);
                }
            }
            });
        } catch (java.lang.Throwable th) {
            this.detectBusy = false;
        }
    }

    /**
     * The frame to analyse, in a buffer that is reused instead of allocated.
     *
     * The camera hands over one full frame per callback and the analysis runs on another thread,
     * so the bytes have to be taken out of the callback's own array before it returns. That copy
     * used to be a fresh array every frame, about 1.4 MB at 720p and eleven megabytes a second,
     * which is most of the 2.9 GB one session allocated and the reason for 113 collections. Two
     * buffers take turns instead. The one handed out two frames ago is free again by now, because
     * the loop never starts a second analysis while one is still running, so a frame in flight is
     * never overwritten. The bytes the analysis sees are exactly the same as before; only the
     * allocation is gone.
     */
    /**
     * Bytes this app has allocated since it started, or -1 when the counter cannot be read.
     *
     * The counter is for the whole process, so anything allocated on the camera thread, the
     * light check thread or the UI thread between two samples lands in whichever stage was being
     * measured. It is still the only way to tell our own small objects from the buffers the
     * detectors allocate, and the difference is two orders of magnitude.
     */
    private static long allocBytes() {
        try {
            java.lang.String s = android.os.Debug.getRuntimeStat("art.gc.bytes-allocated");
            return s == null ? -1L : java.lang.Long.parseLong(s.trim());
        } catch (java.lang.Throwable th) {
            return -1L;
        }
    }

    private static String kb(long bytes) {
        return (bytes / 1024L) + " KB";
    }

    private byte[] spareFrame(byte[] bArr) {
        byte[] spare = this.frameBufFlip ? this.frameBufB : this.frameBufA;
        if (spare == null || spare.length != bArr.length) {
            spare = new byte[bArr.length];
            if (this.frameBufFlip) {
                this.frameBufB = spare;
            } else {
                this.frameBufA = spare;
            }
        }
        java.lang.System.arraycopy(bArr, 0, spare, 0, bArr.length);
        this.frameBufFlip = !this.frameBufFlip;
        return spare;
    }

    private com.instinct.videorecorder.HaarFace.Box bestBox(java.util.List<com.instinct.videorecorder.HaarFace.Box> list) {
        com.instinct.videorecorder.HaarFace.Box box = null;
        for (com.instinct.videorecorder.HaarFace.Box box2 : list) {
            if (box == null || box2.w * box2.h > box.w * box.h || (box2.w * box2.h == box.w * box.h && box2.score > box.score)) {
                box = box2;
            }
        }
        return box;
    }

    private static double[] frameFractions(com.instinct.videorecorder.HaarFace.Box box, int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        double max = i2 / java.lang.Math.max(1, i4);
        double max2 = i3 / java.lang.Math.max(1, i5);
        double d = i6;
        double d2 = i7;
        return new double[]{(i + (box.x * max)) / d, (box.y * max2) / d2, (box.w * max) / d, (box.h * max2) / d2};
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:127:0x0301 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:77:0x0296 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    /**
     * Whether the detector can be left out of this frame. It never can, by his decision.
     *
     * Leaving it out saved only a few milliseconds once the fallback defect was gone, and it
     * cost something he cares about more: the guidance, and with it the centre tone, was only
     * recomputed on the frames the detector ran, so the tone could stop up to 400 ms after he
     * left the centre. He asked for the tone to stop the instant the face leaves, with no delay
     * at all. So every analysed frame now runs the detector and recomputes the guidance and the
     * tone. The method stays as the single place that decision lives, and always answers no.
     */
    private boolean canSkipDetect(long now) {
        return false;
    }

    /**
     * Replaces the guessed numbers with the landmarker's own 3D ones, but only after they have
     * been checked against the numbers this app already trusts.
     */
    private void applyMatrixPose(com.instinct.videorecorder.MpFaceMesh.Mesh m) {
        if (m == null || !m.found) {
            return;
        }
        m.yawLandmarkDeg = m.yawDeg;
        m.rollLandmarkDeg = m.rollDeg;
        m.distanceLandmarkCm = m.distanceCm;
        this.landmarkYawDeg = m.yawDeg;
        this.landmarkRollDeg = m.rollDeg;
        this.landmarkDistanceCm = m.distanceCm;
        com.instinct.videorecorder.MatrixPose.Pose pose = com.instinct.videorecorder.MatrixPose.from(m.matrix);
        if (!pose.ok) {
            return;
        }
        this.matrixPoseSeen++;
        this.matrixYawDeg = pose.yawDeg;
        this.matrixPitchDeg = pose.pitchDeg;
        this.matrixRollDeg = pose.rollDeg;
        this.matrixDistanceCm = pose.distanceCm;
        double eye = m.distanceLandmarkCm;
        boolean plausible = pose.distanceCm >= 15.0d && pose.distanceCm <= 250.0d && (eye <= 0.0d || (pose.distanceCm / eye >= 0.4d && pose.distanceCm / eye <= 2.5d));
        if (this.distanceCheck.offer(plausible)) {
            m.distanceCm = pose.distanceCm;
        }
        this.poseUsingMatrix = this.poseCheck.offer(pose.yawDeg, m.yawLandmarkDeg, pose.rollDeg, m.rollLandmarkDeg);
        if (this.poseUsingMatrix) {
            m.yawDeg = pose.yawDeg;
            m.rollDeg = pose.rollDeg;
        }
    }

    public void analyseFrame(byte[] bArr, int i, int i2, int i3) {
        long uptimeMillis = android.os.SystemClock.uptimeMillis();
        this.frameSeq++;
        synchronized (this.analyseTimes) {
            this.analyseTimes[this.analyseIdx % this.analyseTimes.length] = uptimeMillis;
            this.analyseIdx++;
        }
        long t0 = android.os.SystemClock.uptimeMillis();
        long alloc0 = allocBytes();
        java.util.List<com.instinct.videorecorder.Tracker.Det> dets = null;
        int[] bright = null;
        int bw = 0;
        int bh = 0;
        com.instinct.videorecorder.MpFace mpFace = this.mp;
        boolean skippedDetect = false;
        if (mpFace != null && mpFace.ready && !this.mpBroken && this.canSkipDetect(uptimeMillis)) {
            try {
                if (mpFace.grab(bArr, i, i2, i3)) {
                    skippedDetect = true;
                    this.detSkips++;
                    this.detectorUsed = "advanced, following";
                    bright = mpFace.lastGray;
                    bw = mpFace.lastW;
                    bh = mpFace.lastH;
                }
            } catch (java.lang.Throwable thGrab) {
                android.util.Log.w(TAG, "brightness grab failed", thGrab);
                skippedDetect = false;
            }
        }
        com.instinct.videorecorder.MpFaceMlKit mlkitNow = this.mlkit;
        if (!skippedDetect && mlkitNow != null && mlkitNow.ready) {
            java.util.List<com.instinct.videorecorder.Tracker.Det> mlDets = null;
            try {
                mlDets = mlkitNow.detect(bArr, i, i2, i3);
            } catch (java.lang.Throwable thMl) {
                android.util.Log.w(TAG, "ML Kit detector threw", thMl);
            }
            if (mlDets != null) {
                dets = mlDets;
                this.lastDetAt = uptimeMillis;
                this.detRuns++;
                this.detectorUsed = "ML Kit";
                this.mlKitFrames++;
                bright = mlkitNow.lastGray;
                bw = mlkitNow.lastW;
                bh = mlkitNow.lastH;
            }
        }
        long allocAfterDet = allocBytes();
        if (dets == null && !skippedDetect && mpFace != null && mpFace.ready && !this.mpBroken) {
            try {
                dets = mpFace.detect(bArr, i, i2, i3);
                this.lastDetAt = uptimeMillis;
                this.detRuns++;
                this.detectorUsed = "advanced";
                this.mpFrames++;
                bright = mpFace.lastGray;
                bw = mpFace.lastW;
                bh = mpFace.lastH;
                if (dets != null && dets.isEmpty() && this.frameSeq % 3 == 0 && this.analyseRate(uptimeMillis) >= 5.5d) {
                    java.util.List<com.instinct.videorecorder.Tracker.Det> cropDets = null;
                    try {
                        cropDets = mpFace.detectCentreCrop(bArr, i, i2, i3);
                    } catch (java.lang.Throwable thCrop) {
                        android.util.Log.w(TAG, "centre crop pass failed", thCrop);
                    }
                    if (cropDets != null && !cropDets.isEmpty()) {
                        dets = cropDets;
                        this.detectorUsed = "advanced, centre crop";
                        this.cropPassHits++;
                    }
                    this.cropPassRuns++;
                }
            } catch (java.lang.Throwable th) {
                this.mpBroken = true;
                this.logEvent("advanced detector failed, falling back: " + th);
                android.util.Log.w(TAG, "advanced detector failed", th);
                dets = null;
                if (!this.detectorFailSaid) {
                    this.detectorFailSaid = true;
                    runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.26
                        @Override // java.lang.Runnable
                        public void run() {
                            com.instinct.videorecorder.MainActivity.this.sayQueued(com.instinct.videorecorder.Lang.tr("The face detector has stopped working. Guidance is slower and less accurate now. Please send the diagnostic report."));
                        }
                    });
                }
            }
        }
        if (dets == null && !skippedDetect) {
            com.instinct.videorecorder.HaarFace haarFace = this.haar;
            if (haarFace == null) {
                this.lastAnalyseMs = android.os.SystemClock.uptimeMillis() - t0;
                return;
            }
            this.detectorUsed = "fallback";
            this.haarRuns++;
            this.haarFrames++;
            int[] dims = new int[2];
            int[] gray = com.instinct.videorecorder.FrameGray.nv21ToGray(bArr, i, i2, i3, java.lang.Math.max(i, i2), dims);
            bw = dims[0];
            bh = dims[1];
            bright = gray;
            dets = new java.util.ArrayList<com.instinct.videorecorder.Tracker.Det>();
            if (bw > 0 && bh > 0) {
                java.util.List<com.instinct.videorecorder.HaarFace.Box> found = haarFace.detect(gray, bw, bh, 40);
                for (com.instinct.videorecorder.HaarFace.Box box : found) {
                    com.instinct.videorecorder.Tracker.Det det = new com.instinct.videorecorder.Tracker.Det();
                    det.x = box.x / ((double) bw);
                    det.y = box.y / ((double) bh);
                    det.w = box.w / ((double) bw);
                    det.h = box.h / ((double) bh);
                    det.score = box.score;
                    dets.add(det);
                }
            }
        }
        this.lastAnalyseMs = android.os.SystemClock.uptimeMillis() - t0;
        this.lastDetBlockMs = this.lastAnalyseMs;
        if (this.lastDetBlockMs > this.worstDetBlockMs) {
            this.worstDetBlockMs = this.lastDetBlockMs;
        }
        this.lastRotUsed = i3;
        this.segFrame++;
        int frameNo = this.segFrame;
        com.instinct.videorecorder.MpFaceMesh meshModel = this.mesh;
        if (meshModel != null && meshModel.ready && !this.meshBroken && bright != null && bw > 0 && bh > 0 && frameNo % 3 == 1) {
            long meshStartedAt = android.os.SystemClock.uptimeMillis();
            try {
                com.instinct.videorecorder.MpFaceMesh.Mesh meshResult = meshModel.detect(bright, bw, bh, this.focalMm, (i3 == 90 || i3 == 270) ? this.sensorHmm : this.sensorWmm);
                synchronized (this.meshRecent) {
                    this.meshRecent[this.meshRecentIdx % this.meshRecent.length] = meshModel.lastMs;
                    this.meshRecentIdx++;
                }
                if (meshResult != null) {
                    applyMatrixPose(meshResult);
                    this.lastMesh = meshResult;
                    this.meshAt = uptimeMillis;
                    this.meshMs = (int) meshModel.lastMs;
                }
            } catch (java.lang.Throwable th) {
                this.meshBroken = true;
                this.logEvent("face landmarker failed: " + th);
                android.util.Log.w(TAG, "face landmarker failed", th);
            }
            this.lastMeshBlockMs = android.os.SystemClock.uptimeMillis() - meshStartedAt;
            if (this.lastMeshBlockMs > this.worstMeshBlockMs) {
                this.worstMeshBlockMs = this.lastMeshBlockMs;
            }
        }
        long allocAfterMesh = allocBytes();
        long segStartedAt = android.os.SystemClock.uptimeMillis();
        com.instinct.videorecorder.MpSeg segModel = this.seg;
        if (segModel != null && segModel.ready && !this.segBroken && bright != null && bw > 0 && bh > 0 && frameNo % 3 == 0) {
            if (this.segBusy) {
                this.segSkippedBusy++;
            } else {
                this.segBusy = true;
                final com.instinct.videorecorder.MpSeg segForTask = segModel;
                final int[] grayForTask = bright;
                final int segW = bw;
                final int segH = bh;
                try {
                    this.segPool.execute(new java.lang.Runnable() {
                        @Override // java.lang.Runnable
                        public void run() {
                            segRun(segForTask, grayForTask, segW, segH);
                        }
                    });
                } catch (java.lang.Throwable th) {
                    this.segBusy = false;
                }
            }
        }
        this.lastSegBlockMs = android.os.SystemClock.uptimeMillis() - segStartedAt;
        this.lastLuma = bright != null ? meanLuma(bright) : 0;
        long allocAfterSeg = allocBytes();
        this.lastRestMs = android.os.SystemClock.uptimeMillis() - uptimeMillis;
        if (alloc0 >= 0L && allocAfterDet >= 0L && allocAfterMesh >= 0L && allocAfterSeg >= 0L) {
            long allocEnd = allocBytes();
            if (allocEnd >= 0L) {
                this.allocDetSum += allocAfterDet - alloc0;
                this.allocMeshSum += allocAfterMesh - allocAfterDet;
                this.allocSegSum += allocAfterSeg - allocAfterMesh;
                this.allocRestSum += allocEnd - allocAfterSeg;
                this.allocFrames++;
            }
        }
        if (this.lastRestMs > this.worstRestMs) {
            this.worstRestMs = this.lastRestMs;
        }
        if (skippedDetect) {
            long skippedFor = android.os.SystemClock.uptimeMillis() - uptimeMillis;
            noteFrameDuration(skippedFor);
            synchronized (this.analyseRecent) {
                this.analyseRecent[this.analyseRecentIdx % this.analyseRecent.length] = skippedFor;
                this.analyseRecentIdx++;
            }
            return;
        }
        int faceCount = countFaces(dets, 0.06d);
        int fno = this.frameNo + 1;
        this.frameNo = fno;
        this.framesSinceReconfig = this.framesSinceReconfig + 1;
        this.lastFrameAnalysedAt = uptimeMillis;
        java.lang.StringBuilder dl = new java.lang.StringBuilder();
        int dn = dets == null ? 0 : dets.size();
        dl.append(dn).append(dn == 1 ? " box" : " boxes");
        for (int di = 0; di < dn && di < 4; di++) {
            com.instinct.videorecorder.Tracker.Det d = dets.get(di);
            dl.append(di == 0 ? ": " : "; ").append(di + 1).append(" at ")
                    .append(java.lang.Math.round((d.x + (d.w / 2.0d)) * 100.0d)).append("% across ")
                    .append(java.lang.Math.round((d.y + (d.h / 2.0d)) * 100.0d)).append("% down, ")
                    .append(java.lang.Math.round(d.w * 100.0d)).append("% wide, score ")
                    .append(java.lang.Math.round(d.score * 100.0d) / 100.0d);
        }
        this.lastDetsReport = dl.toString();
        this.lastDetsFrameNo = fno;
        com.instinct.videorecorder.Tracker.State state = this.tracker.update(dets, bw, bh, uptimeMillis, faceCount);
        this.lastMovePx = state.movedPx;
        noteMove(uptimeMillis, state.movedPx);
        boolean has = state.locked && state.w > 0.0d && state.missingMs < 400;
        double bx = has ? state.x : 0.0d;
        double by = has ? state.y : 0.0d;
        double bwd = has ? state.w : 0.0d;
        double bhd = has ? state.h : 0.0d;
        if (has && !this.rotLocked) {
            this.rotLocked = true;
            this.prefs.edit().putInt(this.facing == 1 ? "rot_front" : "rot_back", i3).apply();
            this.logEvent("rotation saved and locked at " + i3);
        }
        if (has) {
            this.lastBestW = bwd;
            this.lastBestCx = bx + (bwd / 2.0d);
            this.lastBestCy = by + (bhd / 2.0d);
            this.lastFaceAt = uptimeMillis;
            this.lastFacePxW = (int) java.lang.Math.round(bwd * ((double) (bw > 0 ? bw : i)));
            this.lastBoxX = bx;
            this.lastBoxY = by;
            this.lastBoxW = bwd;
            this.lastBoxH = bhd;
            this.lastBoxPxW = (int) java.lang.Math.round(bwd * ((double) (bw > 0 ? bw : i)));
            this.lastBoxPxH = (int) java.lang.Math.round(bhd * ((double) (bh > 0 ? bh : i2)));
            this.lastBoxAt = uptimeMillis;
            this.lastBoxFrameNo = fno;
            this.traceNo[this.traceN % 10] = fno;
            this.traceCy[this.traceN % 10] = (int) java.lang.Math.round((by + (bhd / 2.0d)) * 100.0d);
            this.traceRot[this.traceN % 10] = i3;
            this.traceN = this.traceN + 1;
        }
        this.faceCountNow = faceCount;
        int countToSay = this.countGate.step(faceCount, uptimeMillis);
        this.faceCountSpoken = this.countGate.spoken();
        this.faceCountSpokeAt = this.countGate.spokeAt();
        if (countToSay >= 2) {
            this.pendingCountText = com.instinct.videorecorder.Talk.faceCountWords(countToSay);
            this.pendingCountSay = true;
            this.logEvent(this.pendingCountText);
        }
        int centreLuma = bright != null ? centreLuma(bright, bw, bh) : 0;
        int boxLuma = (bright == null || !has) ? -1 : meanLumaRect(bright, bw, bh, bx, by, bwd, bhd);
        if (boxLuma >= 0) {
            this.darkState = com.instinct.videorecorder.Light.next(this.darkState, boxLuma);
        } else {
            this.darkState = com.instinct.videorecorder.Light.nextNoFace(this.darkState, centreLuma);
        }
        this.lastBoxLuma = boxLuma;
        this.lastCentreLuma = centreLuma;
        java.lang.String[] guide;
        if (this.haar == null && this.mp == null) {
            guide = new java.lang.String[]{"starting", "Getting the camera ready. One moment."};
        } else if (!has) {
            if (this.darkState) {
                guide = new java.lang.String[]{"dark", "It is too dark to see your face. Move to a brighter place, or turn on a light."};
            } else {
                guide = new java.lang.String[]{"none", "No face in view. Point the camera at your face, and check that the light is on your face."};
            }
        } else {
            guide = com.instinct.videorecorder.Guide.analyse(bx, by, bwd, bhd, true, this.darkState);
        }
        if (has) {
            this.lastOffsetX = (bx + (bwd / 2.0d)) - 0.5d;
            this.lastOffsetY = (by + (bhd / 2.0d)) - 0.45d;
            this.lastOffsetPxX = this.lastOffsetX * ((double) (bw > 0 ? bw : i));
            this.lastOffsetPxY = this.lastOffsetY * ((double) (bh > 0 ? bh : i2));
            this.analysisW = bw > 0 ? bw : i;
            this.analysisH = bh > 0 ? bh : i2;
        }
        java.lang.String extra = "";
        java.lang.String extraKey = "";
        com.instinct.videorecorder.MpFaceMesh.Mesh meshNow = this.lastMesh;
        if (meshNow != null && meshNow.found && has) {
            double d = meshNow.yawDeg;
            if (this.yawState == 0) {
                if (d > 25.0d) {
                    this.yawState = 1;
                } else if (d < -25.0d) {
                    this.yawState = 2;
                }
            } else if (this.yawState == 1) {
                if (d < 15.0d) {
                    this.yawState = 0;
                }
            } else if (d > -15.0d) {
                this.yawState = 0;
            }
            this.pitchState = com.instinct.videorecorder.Talk.nextPitchState(this.pitchState, meshNow.pitchRatio);
            double abs = java.lang.Math.abs(meshNow.rollDeg);
            if (this.rollState == 0) {
                if (abs > 12.0d) {
                    this.rollState = 1;
                }
            } else if (abs < 7.0d) {
                this.rollState = 0;
            }
            if (com.instinct.videorecorder.Guide.centred(guide[0])) {
                if (this.yawState == 1) {
                    extra = extra + " Turn your head right.";
                    extraKey = extraKey + "|yaw=left";
                } else if (this.yawState == 2) {
                    extra = extra + " Turn your head left.";
                    extraKey = extraKey + "|yaw=right";
                }
                if (this.pitchState == 1) {
                    extra = extra + " Chin up a little.";
                    extraKey = extraKey + "|chin=up";
                } else if (this.pitchState == 2) {
                    extra = extra + " Chin down a little.";
                    extraKey = extraKey + "|chin=down";
                }
                if (this.rollState == 1) {
                    extra = extra + " Keep your head straight.";
                    extraKey = extraKey + "|tilt=yes";
                }
                double distCm = meshNow.distanceCm;
                if (distCm > 0.0d) {
                    this.distState = com.instinct.videorecorder.Talk.nextDistState(this.distState, distCm);
                    extra = extra + com.instinct.videorecorder.Talk.distanceLine(this.distState);
                    if (this.distState == 1) {
                        extraKey = extraKey + "|dist=far";
                    } else if (this.distState == 2) {
                        extraKey = extraKey + "|dist=near";
                    }
                }
            }
        } else if (!has) {
            this.yawState = 0;
            this.pitchState = 0;
            this.rollState = 0;
            this.distState = 0;
        }
        com.instinct.videorecorder.MpSeg.Reading segNow = this.lastSeg;
        if (segNow != null && segNow.ok && segNow.backlit) {
            extra = extra + " The light is behind you. Turn around.";
            extraKey = extraKey + "|backlit=yes";
        }
        // The light gets its own announcement when it changes, because it was being swallowed by
        // the centring line: he was told about the frame and never about the light. It is queued
        // as pending and spoken by the 250 ms tick only when the voice is free, so it can never
        // interrupt a line that is still speaking, and it is dropped if the moment has passed.
        int lightNow = this.darkState ? 1 : ((segNow != null && segNow.ok && segNow.backlit) ? 2 : 0);
        if (this.lightStateSpoken < 0) {
            this.lightStateSpoken = lightNow;
            this.lightStateCandidate = lightNow;
            this.lightCandidateSince = uptimeMillis;
        } else if (lightNow != this.lightStateCandidate) {
            // A flicker is not a change: the new state has to hold before it is worth saying.
            this.lightStateCandidate = lightNow;
            this.lightCandidateSince = uptimeMillis;
        } else if (lightNow != this.lightStateSpoken && this.pendingLightState < 0 && uptimeMillis - this.lightCandidateSince >= 600L) {
            this.lightChangesSeen++;
            if (this.photoQuiet || uptimeMillis < this.diagnosticUntil) {
                this.lightAnnouncementsDropped++;
                this.lightStateSpoken = lightNow;
            } else if (uptimeMillis - this.lastLightAnnouncedAt < 8000L) {
                // Said too recently to say again. The state is recorded so it is not owed later.
                this.lightAnnouncementsSkipped++;
                this.lightStateSpoken = lightNow;
            } else {
                this.pendingLightState = lightNow;
                this.pendingLightAt = uptimeMillis;
            }
        }
        if (com.instinct.videorecorder.Guide.centred(guide[0]) && extra.length() == 0 && !this.speechBusy(uptimeMillis)) {
            com.instinct.videorecorder.MpSeg.Reading segPerfect = this.lastSeg;
            double distPerfect = (meshNow != null && meshNow.found) ? meshNow.distanceCm : 0.0d;
            java.lang.String perfect = com.instinct.videorecorder.Talk.perfectLine(true, true, this.distState, distPerfect, segPerfect != null && segPerfect.ok, segPerfect != null && segPerfect.ok && segPerfect.backlit, this.darkState, faceCount);
            if (perfect.length() > 0) {
                extra = extra + perfect;
                extraKey = extraKey + "|perfect=yes";
            }
        }
        final boolean liveBox = has;
        final boolean centreLatched = has && this.centreLatch.step(bx, by, bwd, bhd, has);
        if (has) {
            java.lang.String gk = guide[0];
            java.lang.String vTok = "";
            int vAt = gk.indexOf("|v=");
            if (vAt >= 0) {
                int vEnd = gk.indexOf('|', vAt + 3);
                vTok = vEnd < 0 ? gk.substring(vAt + 3) : gk.substring(vAt + 3, vEnd);
            }
            if (vTok.length() == 0) {
                vTok = "in";
            }
            int slotNow = (this.traceN - 1) % 10;
            if (slotNow < 0) {
                slotNow = slotNow + 10;
            }
            this.traceTag[slotNow] = (centreLatched ? "tone on" : "tone off") + ", words " + vTok;
            if (centreLatched) {
                this.toneOnFrames = this.toneOnFrames + 1;
            }
            if (centreLatched && !com.instinct.videorecorder.Guide.centredPosition(gk)) {
                this.toneWordMismatch = this.toneWordMismatch + 1;
            }
        }
        final boolean centreTight = has && this.centreLatch.tight();
        if (has) {
            this.curBoxLuma = boxLuma;
            this.curDx = (bx + (bwd / 2.0d)) - 0.5d;
            this.curDy = (by + (bhd / 2.0d)) - com.instinct.videorecorder.Guide.TARGET_Y;
            this.curBoxX = bx;
            this.curBoxY = by;
            this.curBoxW = bwd;
            this.curBoxH = bhd;
        }
        final java.lang.String key = guide[0] + extraKey;
        java.lang.String englishText = extra.isEmpty() ? guide[1] : guide[1] + extra;
        java.lang.String translatedText = com.instinct.videorecorder.Lang.buildGuidance(key);
        final java.lang.String text = translatedText != null ? translatedText : englishText;
        final boolean changed = true ^ key.equals(this.lastVerdictKey);
        this.lastVerdictKey = key;
        this.lastVerdictText = text;
        this.lastVerdictAt = uptimeMillis;
        this.snap = new com.instinct.videorecorder.MainActivity.Snap(dets == null ? 0 : dets.size(), key, text, bwd, bx + (bwd / 2.0d), by + (bhd / 2.0d), this.lastLuma, i3, this.searchMode);
        runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.25
            @Override // java.lang.Runnable
            public void run() {
                if (changed) {
                    com.instinct.videorecorder.MainActivity.this.repeatCount = 0;
                    com.instinct.videorecorder.MainActivity.this.noteGuideChange();
                }
                boolean centred = centreLatched;
                if (centred && !com.instinct.videorecorder.MainActivity.this.centredNow) {
                    com.instinct.videorecorder.MainActivity.this.centredDips++;
                }
                com.instinct.videorecorder.MainActivity.this.centredNow = centred;
                int cue = com.instinct.videorecorder.MainActivity.this.cueGate.step(centred, android.os.SystemClock.uptimeMillis());
                if (cue == 1) {
                    if (com.instinct.videorecorder.MainActivity.this.photoQuiet && android.os.SystemClock.uptimeMillis() - com.instinct.videorecorder.MainActivity.this.lastPhotoAt > 1500L) {
                        com.instinct.videorecorder.MainActivity.this.photoQuiet = false;
                    }
                    com.instinct.videorecorder.MainActivity.this.centredEntries++;
                    com.instinct.videorecorder.MainActivity.this.centredAnnounced++;
                    com.instinct.videorecorder.MainActivity.this.centreCue();
                    // Auto fires only in the tight band, never in the tone's margin: the photo is
                    // the strictest case, so this call is the one that demands it.
                } else if (cue == -1) {
                    com.instinct.videorecorder.MainActivity.this.stopBeep();
                }
                // Automatic photo, built on the trigger that already reached the shot: the centre cue
                // fires 1 on the frame the face enters the band, which is the arrival the tone sounds
                // for. That arrival arms the shot. The shot then waits until the face has held still
                // for the chosen time, and the wait starts again whenever the face moves. The shot
                // disarms, so a new arrival is needed for the next photo: one steady visit, one photo,
                // no rapid fire. A camera that is still writing or rebuilding does not consume the
                // wait: the shot fires the moment the camera is free.
                if (com.instinct.videorecorder.MainActivity.this.photoMode && com.instinct.videorecorder.MainActivity.this.autoPhoto) {
                    long settleNow = android.os.SystemClock.uptimeMillis();
                    if (cue == 1) {
                        com.instinct.videorecorder.MainActivity.this.settleArmed = true;
                        com.instinct.videorecorder.MainActivity.this.tightSince = settleNow;
                        com.instinct.videorecorder.MainActivity.this.tightDx = com.instinct.videorecorder.MainActivity.this.curDx;
                        com.instinct.videorecorder.MainActivity.this.tightDy = com.instinct.videorecorder.MainActivity.this.curDy;
                        com.instinct.videorecorder.MainActivity.this.autoArmedCount++;
                    }
                    if (!centred) {
                        if (com.instinct.videorecorder.MainActivity.this.outOfBandSince == 0L) {
                            com.instinct.videorecorder.MainActivity.this.outOfBandSince = settleNow;
                        }
                    } else {
                        com.instinct.videorecorder.MainActivity.this.outOfBandSince = 0L;
                    }
                    if (!com.instinct.videorecorder.MainActivity.this.settleArmed
                            && com.instinct.videorecorder.MainActivity.this.outOfBandSince != 0L
                            && settleNow - com.instinct.videorecorder.MainActivity.this.outOfBandSince > 1000L) {
                        // A second out of the band is a fresh visit, whether or not the cue gate
                        // fires again. This is what re-arms it for the next photo.
                        com.instinct.videorecorder.MainActivity.this.settleArmed = true;
                        com.instinct.videorecorder.MainActivity.this.tightSince = 0L;
                        com.instinct.videorecorder.MainActivity.this.autoArmedCount++;
                    }
                    if (!com.instinct.videorecorder.MainActivity.this.settleArmed) {
                        if (centred) {
                            com.instinct.videorecorder.MainActivity.this.autoHeldInBand++;
                        }
                    } else if (!centred) {
                        // A dropped frame or a step out of the centre band is not a reason to give up:
                        // the wait restarts and the arm is kept, so a dark room where the box flickers
                        // still ends in a photo instead of nothing.
                        com.instinct.videorecorder.MainActivity.this.tightSince = 0L;
                        com.instinct.videorecorder.MainActivity.this.autoFrameDrops++;
                    } else {
                        double dxNow = com.instinct.videorecorder.MainActivity.this.curDx;
                        double dyNow = com.instinct.videorecorder.MainActivity.this.curDy;
                        if (com.instinct.videorecorder.MainActivity.this.tightSince == 0L) {
                            com.instinct.videorecorder.MainActivity.this.tightSince = settleNow;
                            com.instinct.videorecorder.MainActivity.this.tightDx = dxNow;
                            com.instinct.videorecorder.MainActivity.this.tightDy = dyNow;
                        } else if (java.lang.Math.abs(dxNow - com.instinct.videorecorder.MainActivity.this.tightDx) > 0.025d
                                || java.lang.Math.abs(dyNow - com.instinct.videorecorder.MainActivity.this.tightDy) > 0.025d) {
                            com.instinct.videorecorder.MainActivity.this.tightSince = settleNow;
                            com.instinct.videorecorder.MainActivity.this.tightDx = dxNow;
                            com.instinct.videorecorder.MainActivity.this.tightDy = dyNow;
                            com.instinct.videorecorder.MainActivity.this.autoSettleRestarts++;
                        }
                        long settleNeed = com.instinct.videorecorder.MainActivity.this.autoSettleMode == 0 ? 600L : 2600L;
                        boolean cameraFree = !com.instinct.videorecorder.MainActivity.this.photoBusy
                                && com.instinct.videorecorder.MainActivity.this.session != null
                                && com.instinct.videorecorder.MainActivity.this.sessionReady
                                && com.instinct.videorecorder.MainActivity.this.photoReader != null;
                        if (!cameraFree) {
                            com.instinct.videorecorder.MainActivity.this.autoWaitedForCamera++;
                        } else if (settleNow - com.instinct.videorecorder.MainActivity.this.tightSince >= settleNeed) {
                            // Counted only when the capture request was really issued, which is what
                            // takePhoto's answer means. A refusal leaves it armed to try again.
                            if (!com.instinct.videorecorder.Guide.centredPosition(key)) {
                                com.instinct.videorecorder.MainActivity.this.autoFiredInMargin++;
                            }
                            if (com.instinct.videorecorder.MainActivity.this.takePhoto(false)) {
                                com.instinct.videorecorder.MainActivity.this.autoFired++;
                                com.instinct.videorecorder.MainActivity.this.settleArmed = false;
                                com.instinct.videorecorder.MainActivity.this.tightSince = 0L;
                            } else {
                                com.instinct.videorecorder.MainActivity.this.autoRefused++;
                            }
                        }
                    }
                } else {
                    com.instinct.videorecorder.MainActivity.this.settleArmed = false;
                    com.instinct.videorecorder.MainActivity.this.tightSince = 0L;
                }
                boolean offCentre = liveBox && !centred && com.instinct.videorecorder.Guide.hasBox(key);
                if (offCentre) {
                    com.instinct.videorecorder.MainActivity.this.startOffCue();
                } else {
                    com.instinct.videorecorder.MainActivity.this.stopOffCue();
                }
                if (com.instinct.videorecorder.MainActivity.this.recording) {
                    com.instinct.videorecorder.MainActivity.this.noteTakeFrame(liveBox, android.os.SystemClock.uptimeMillis());
                }
                com.instinct.videorecorder.MainActivity.this.guide(key, text);
                if (com.instinct.videorecorder.MainActivity.this.pendingCountSay) {
                    com.instinct.videorecorder.MainActivity.this.pendingCountSay = false;
                    com.instinct.videorecorder.MainActivity.this.sayQueued(com.instinct.videorecorder.MainActivity.this.pendingCountText);
                }
            }
        });
        long wholeFrameMs = android.os.SystemClock.uptimeMillis() - uptimeMillis;
        noteFrameDuration(wholeFrameMs);
        synchronized (this.analyseRecent) {
            this.analyseRecent[this.analyseRecentIdx % this.analyseRecent.length] = wholeFrameMs;
            this.analyseRecentIdx++;
        }
    }

    /** Counts how the frames are spread, so a few long stalls cannot hide inside an average. */
    void noteFrameDuration(long ms) {
        this.framesCounted++;
        if (ms > 100L) {
            this.framesOver100++;
        }
        if (ms > 200L) {
            this.framesOver200++;
        }
        if (ms > 400L) {
            this.framesOver400++;
        }
    }

    /** Faces big enough to be a person, not a photo on the wall. */
    private static int countFaces(java.util.List<com.instinct.videorecorder.Tracker.Det> dets, double minWidth) {
        if (dets == null) {
            return 0;
        }
        int n = 0;
        for (int i = 0; i < dets.size(); i++) {
            com.instinct.videorecorder.Tracker.Det d = dets.get(i);
            if (d != null && d.w >= minWidth) {
                n++;
            }
        }
        return n;
    }

    private static int meanLumaRect(int[] iArr, int i, int i2, double d, double d2, double d3, double d4) {
        if (i <= 0 || i2 <= 0 || d3 <= 0.0d || d4 <= 0.0d) {
            return -1;
        }
        int max = java.lang.Math.max(0, (int) (d * i));
        int max2 = java.lang.Math.min(i, (int) ((d + d3) * i));
        int max3 = java.lang.Math.max(0, (int) (d2 * i2));
        int min = java.lang.Math.min(i2, (int) ((d2 + d4) * i2));
        long j = 0;
        int i3 = 0;
        for (int i4 = max3; i4 < min; i4++) {
            int i5 = i4 * i;
            for (int i6 = max; i6 < max2; i6++) {
                j += iArr[i5 + i6];
                i3++;
            }
        }
        return i3 > 0 ? (int) (j / i3) : -1;
    }

    private static int centreLuma(int[] iArr, int i, int i2) {
        if (i <= 0 || i2 <= 0) {
            return 0;
        }
        int i3 = i / 4;
        int i4 = i - i3;
        int i5 = i2 / 6;
        int i6 = i2 - i5;
        long j = 0;
        int i7 = 0;
        while (i5 < i6) {
            int i8 = i5 * i;
            for (int i9 = i3; i9 < i4; i9++) {
                j += iArr[i8 + i9];
                i7++;
            }
            i5++;
        }
        if (i7 > 0) {
            return (int) (j / i7);
        }
        return 0;
    }

    private static int meanLuma(int[] iArr) {
        if (iArr.length == 0) {
            return 0;
        }
        long j = 0;
        for (int i : iArr) {
            j += i;
        }
        return (int) (j / iArr.length);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public java.lang.String qualityName(int i) {
        if (i == 1) {
            return "Medium, 720p";
        }
        if (i == 2) {
            return "Low, 480p";
        }
        return "High, 1080p";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public android.media.CamcorderProfile pickProfile() {
        int[] iArr;
        int i = this.qualitySel;
        if (i == 1) {
            iArr = new int[]{5, 1};
        } else if (i == 2) {
            iArr = new int[]{4, 0};
        } else {
            iArr = new int[]{6, 1};
        }
        for (int i2 : iArr) {
            if (android.media.CamcorderProfile.hasProfile(this.cameraId, i2)) {
                return android.media.CamcorderProfile.get(this.cameraId, i2);
            }
        }
        return android.media.CamcorderProfile.get(this.cameraId, 0);
    }

    private static long freeBytes(java.io.File file) {
        if (file == null) {
            return -1L;
        }
        try {
            android.os.StatFs statFs = new android.os.StatFs(file.getAbsolutePath());
            long bytes = statFs.getAvailableBytes();
            if (bytes > 0L) {
                return bytes;
            }
        } catch (java.lang.Throwable th) {
            android.util.Log.w(TAG, "StatFs available bytes failed for " + file, th);
        }
        try {
            android.os.StatFs statFs2 = new android.os.StatFs(file.getAbsolutePath());
            long bytes2 = statFs2.getAvailableBlocksLong() * statFs2.getBlockSizeLong();
            if (bytes2 > 0L) {
                return bytes2;
            }
        } catch (java.lang.Throwable th2) {
            android.util.Log.w(TAG, "StatFs blocks failed for " + file, th2);
        }
        try {
            long usable = file.getUsableSpace();
            if (usable > 0L) {
                return usable;
            }
        } catch (java.lang.Throwable th3) {
            android.util.Log.w(TAG, "usable space failed for " + file, th3);
        }
        return -1L;
    }

    /** The first place that will answer with a real number, and the place it came from. */
    private long freeBytesAnywhere() {
        this.freeSpaceSource = "";
        java.io.File[] candidates = {getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES), getExternalFilesDir(null), getFilesDir(), android.os.Environment.getDataDirectory()};
        for (java.io.File file : candidates) {
            if (file == null) {
                continue;
            }
            long bytes = freeBytes(file);
            if (bytes >= 0L) {
                this.freeSpaceSource = file.getAbsolutePath();
                return bytes;
            }
        }
        return -1L;
    }

    private static java.lang.String sizeWords(long bytes) {
        if (bytes < 0L) {
            return "unknown";
        }
        if (bytes >= 1073741824L) {
            return (java.lang.Math.round((bytes / 1073741824.0d) * 10.0d) / 10.0d) + " GB";
        }
        return (bytes / 1048576L) + " MB";
    }

    /** Twice what five minutes at the chosen profile would write, because Save copies the file too. */
    private static long neededBytes(android.media.CamcorderProfile camcorderProfile) {
        long bitRate = ((long) camcorderProfile.videoBitRate + (long) camcorderProfile.audioBitRate) / 8L;
        if (bitRate <= 0L) {
            bitRate = 2200000L;
        }
        return bitRate * 300L * 2L;
    }

    /** Length in milliseconds when the file has a video track and a readable duration, else -1. */
    private static long fileDurationMs(java.io.File file) {
        android.media.MediaMetadataRetriever mediaMetadataRetriever = new android.media.MediaMetadataRetriever();
        try {
            mediaMetadataRetriever.setDataSource(file.getAbsolutePath());
            java.lang.String duration = mediaMetadataRetriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION);
            java.lang.String hasVideo = mediaMetadataRetriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO);
            if (duration == null || !"yes".equals(hasVideo)) {
                return -1L;
            }
            return java.lang.Long.parseLong(duration);
        } catch (java.lang.Throwable th) {
            return -1L;
        } finally {
            try {
                mediaMetadataRetriever.release();
            } catch (java.lang.Throwable th2) {
            }
        }
    }

    private java.io.File newMovieFile() {
        java.io.File externalFilesDir = getExternalFilesDir(android.os.Environment.DIRECTORY_MOVIES);
        if (externalFilesDir == null) {
            externalFilesDir = getFilesDir();
        }
        if (!externalFilesDir.exists()) {
            externalFilesDir.mkdirs();
        }
        return new java.io.File(externalFilesDir, "video-" + new java.text.SimpleDateFormat("yyyy-MM-dd-HHmmss", java.util.Locale.US).format(new java.util.Date()) + ".mp4");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRecording() {
        stopBeep();
        if (this.recording || this.cameraDevice == null || !this.sessionReady) {
            if (this.cameraDevice == null) {
                say(com.instinct.videorecorder.Lang.tr("The camera is not on yet."));
                return;
            }
            return;
        }
        this.savedUri = null;
        android.media.CamcorderProfile pickProfile = pickProfile();
        this.startFreeBytes = freeBytesAnywhere();
        this.startFreeSource = this.freeSpaceSource;
        long needed = neededBytes(pickProfile);
        this.startFreeWanted = needed;
        this.logEvent("free space at start: " + sizeWords(this.startFreeBytes) + " from " + (this.startFreeSource.length() == 0 ? "nowhere" : this.startFreeSource) + ", wanted " + sizeWords(needed));
        if (this.startFreeBytes >= 0L && this.startFreeBytes < needed) {
            say(com.instinct.videorecorder.Lang.tr("There is not enough free space to record. Free some space, then try again."));
            return;
        }
        this.recTotalMs = 0L;
        this.recFaceMs = 0L;
        this.recOutMs = 0L;
        this.recLastTick = 0L;
        this.recOutStart = 0L;
        this.recOutSegments.clear();
        this.currentFile = newMovieFile();
        this.recorder = new android.media.MediaRecorder();
        try {
            boolean isChecked = this.soundBox.isChecked();
            if (isChecked) {
                this.recorder.setAudioSource(1);
            }
            this.recorder.setVideoSource(2);
            this.recorder.setProfile(pickProfile);
            if (isChecked) {
                this.recorder.setAudioSamplingRate(48000);
                this.recorder.setAudioEncodingBitRate(192000);
            }
            this.recorder.setOutputFile(this.currentFile.getAbsolutePath());
            this.recorder.setOrientationHint(recorderOrientationHint());
            this.recorder.prepare();
            this.recorderSurface = this.recorder.getSurface();
            this.pendingRecordStart = true;
            createSession(true);
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "record start failed", e);
            this.pendingRecordStart = false;
            safeReleaseRecorder();
            this.recorderSurface = null;
            say(com.instinct.videorecorder.Lang.tr("Recording could not start. Double tap Start recording to try again."));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRecorderNow() {
        stopBeep();
        try {
            this.recorder.start();
            logEvent("recorder started");
            this.pendingRecordStart = false;
            this.recording = true;
            this.recStartedAt = android.os.SystemClock.uptimeMillis();
            applyVideoLight();
            this.paused = false;
            runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.26
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.updateUi();
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Recording."));
                }
            });
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "recorder start failed", e);
            this.pendingRecordStart = false;
            runOnUiThread(new java.lang.Runnable() { // from class: com.instinct.videorecorder.MainActivity.27
                @Override // java.lang.Runnable
                public void run() {
                    com.instinct.videorecorder.MainActivity.this.safeReleaseRecorder();
                    com.instinct.videorecorder.MainActivity.this.recorderSurface = null;
                    com.instinct.videorecorder.MainActivity.this.createSession(false);
                    com.instinct.videorecorder.MainActivity.this.say(com.instinct.videorecorder.Lang.tr("Recording could not start. Double tap Start recording to try again."));
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void pauseOrResume() {
        android.media.MediaRecorder mediaRecorder;
        if (!this.recording || (mediaRecorder = this.recorder) == null) {
            return;
        }
        try {
            if (!this.paused) {
                mediaRecorder.pause();
                this.paused = true;
                say(com.instinct.videorecorder.Lang.tr("Paused."));
            } else {
                mediaRecorder.resume();
                this.paused = false;
                say(com.instinct.videorecorder.Lang.tr("Recording."));
            }
            updateUi();
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "pause failed", e);
            say(com.instinct.videorecorder.Lang.tr("Pause is not supported on this phone."));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopRecording() {
        boolean z;
        if (!this.recording) {
            return;
        }
        try {
            if (this.paused) {
                this.recorder.resume();
                this.paused = false;
            }
            this.recorder.stop();
            z = true;
        } catch (java.lang.RuntimeException e) {
            android.util.Log.w(TAG, "stop failed", e);
            z = false;
        }
        long wallMs = this.recStartedAt == 0 ? 0L : android.os.SystemClock.uptimeMillis() - this.recStartedAt;
        safeReleaseRecorder();
        logEvent("recorder stopped");
        this.recording = false;
        applyVideoLight();
        this.recStartedAt = 0;
        this.paused = false;
        this.recorderSurface = null;
        createSession(false);
        java.io.File file2 = this.currentFile;
        long durationMs = (file2 == null || !file2.exists()) ? -1L : fileDurationMs(file2);
        this.lastTakeMs = durationMs;
        this.recStartedAtShown = wallMs > 0L ? android.os.SystemClock.uptimeMillis() - wallMs : 0L;
        this.lastWallMs = wallMs;
        this.lastDropMs = (durationMs > 0L && wallMs > durationMs + 1500L) ? wallMs - durationMs : 0L;
        this.lastTakePlayable = durationMs > 0L;
        if (file2 != null && file2.exists()) {
            this.logEvent("take: file " + durationMs + " ms, wall clock " + wallMs + " ms, gap " + this.lastDropMs + " ms");
        }
        if (durationMs <= 0L) {
            if (file2 != null && file2.exists() && !z && file2.length() >= 1000L) {
                // stop() failed and the file cannot be read: keep it for the report, but do not offer Save
                updateUi();
                say(com.instinct.videorecorder.Lang.tr("The video file is damaged and will not play. Record again."));
                return;
            }
            if (file2 != null) {
                file2.delete();
            }
            this.currentFile = null;
            updateUi();
            say(com.instinct.videorecorder.Lang.tr("Nothing was recorded. Double tap Start recording to try again."));
            return;
        }
        java.lang.String frameSummary = finishTakeFrames();
        showResult();
        say(com.instinct.videorecorder.Lang.tr("Recording saved in the app. Choose Save video to phone, or Share video.") + " " + com.instinct.videorecorder.Lang.stopLine((int) (durationMs / 1000L)) + (frameSummary.length() > 0 ? " " + frameSummary : ""));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /** Keeps the elapsed time on screen up to date without ever speaking it. */
    private void updateElapsedText(long now) {
        android.widget.TextView textView = this.elapsedView;
        if (textView == null) {
            return;
        }
        if (!this.recording || this.recStartedAt == 0L) {
            if (textView.getVisibility() != 8) {
                textView.setVisibility(8);
                this.elapsedShown = -1;
            }
            return;
        }
        if (this.paused) {
            return;
        }
        int seconds = (int) ((now - this.recStartedAt) / 1000L);
        if (seconds == this.elapsedShown) {
            return;
        }
        this.elapsedShown = seconds;
        java.lang.String text = com.instinct.videorecorder.Lang.elapsedText(seconds);
        textView.setText(text);
        textView.setContentDescription(text);
        if (textView.getVisibility() != 0) {
            textView.setVisibility(0);
        }
    }

    public void safeReleaseRecorder() {
        android.media.MediaRecorder mediaRecorder = this.recorder;
        if (mediaRecorder != null) {
            try {
                mediaRecorder.reset();
            } catch (java.lang.RuntimeException e) {
            }
            try {
                this.recorder.release();
            } catch (java.lang.RuntimeException e2) {
            }
            this.recorder = null;
        }
    }

    private void showResult() {
        if (this.currentFile == null) {
            return;
        }
        this.inResult = true;
        this.recordPanel.setVisibility(8);
        this.resultPanel.setVisibility(0);
        moveReportButton(true);
        try {
            this.player.setVideoPath(this.currentFile.getAbsolutePath());
            this.player.seekTo(1);
        } catch (java.lang.Exception e) {
        }
        updateUi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showRecordPanel() {
        this.inResult = false;
        this.resultPanel.setVisibility(8);
        this.recordPanel.setVisibility(0);
        moveReportButton(false);
        try {
            this.player.stopPlayback();
        } catch (java.lang.Exception e) {
        }
        updateUi();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public android.net.Uri saveToGallery() {
        java.io.File file = this.currentFile;
        if (file == null || !file.exists()) {
            say(com.instinct.videorecorder.Lang.tr("There is no video to save."));
            return null;
        }
        if (this.savedUri != null) {
            say(com.instinct.videorecorder.Lang.tr("The video is already saved in Movies, Video Recorder."));
            return this.savedUri;
        }
        java.lang.String name = this.currentFile.getName();
        try {
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                android.content.ContentValues contentValues = new android.content.ContentValues();
                contentValues.put("_display_name", name);
                contentValues.put("mime_type", "video/mp4");
                contentValues.put("relative_path", android.os.Environment.DIRECTORY_MOVIES + "/Video Recorder");
                contentValues.put("is_pending", (java.lang.Integer) 1);
                android.net.Uri insert = getContentResolver().insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues);
                if (insert == null) {
                    say(com.instinct.videorecorder.Lang.tr("The video could not be saved."));
                    return null;
                }
                copy(new java.io.FileInputStream(this.currentFile), getContentResolver().openOutputStream(insert));
                android.content.ContentValues contentValues2 = new android.content.ContentValues();
                contentValues2.put("is_pending", (java.lang.Integer) 0);
                getContentResolver().update(insert, contentValues2, null, null);
                this.savedUri = insert;
            } else {
                java.io.File file2 = new java.io.File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_MOVIES), "Video Recorder");
                if (!file2.exists()) {
                    file2.mkdirs();
                }
                java.io.File file3 = new java.io.File(file2, name);
                copy(new java.io.FileInputStream(this.currentFile), new java.io.FileOutputStream(file3));
                android.content.ContentValues contentValues3 = new android.content.ContentValues();
                contentValues3.put("_data", file3.getAbsolutePath());
                contentValues3.put("mime_type", "video/mp4");
                contentValues3.put("title", name);
                this.savedUri = getContentResolver().insert(android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues3);
            }
            say(com.instinct.videorecorder.Lang.tr("Saved. The video is in Movies, Video Recorder."));
            return this.savedUri;
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "save failed", e);
            say(com.instinct.videorecorder.Lang.tr("The video could not be saved."));
            return null;
        }
    }

    private void copy(java.io.InputStream inputStream, java.io.OutputStream outputStream) throws java.lang.Exception {
        try {
            byte[] bArr = new byte[65536];
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    break;
                } else {
                    outputStream.write(bArr, 0, read);
                }
            }
            outputStream.flush();
            try {
                inputStream.close();
            } catch (java.lang.Exception e) {
            }
            try {
                outputStream.close();
            } catch (java.lang.Exception e2) {
            }
        } finally {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void shareVideo() {
        if (this.savedUri == null && saveToGallery() == null) {
            return;
        }
        try {
            android.content.Intent intent = new android.content.Intent("android.intent.action.SEND");
            intent.setType("video/mp4");
            intent.putExtra("android.intent.extra.STREAM", this.savedUri);
            intent.addFlags(1);
            startActivity(android.content.Intent.createChooser(intent, "Share video"));
            say(com.instinct.videorecorder.Lang.tr("Choose where to share the video."));
        } catch (java.lang.Exception e) {
            android.util.Log.w(TAG, "share failed", e);
            say(com.instinct.videorecorder.Lang.tr("Sharing did not open."));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateUi() {
        android.widget.Button button = this.btnStart;
        if (button == null) {
            return;
        }
        button.setEnabled(this.cameraOpen && !this.recording);
        this.btnFlip.setEnabled(!this.recording);
        updateFlipLabel();
        this.btnPause.setEnabled(this.recording);
        this.btnPause.setText(com.instinct.videorecorder.Lang.tr(this.paused ? "Resume recording" : "Pause recording"));
        this.btnStop.setEnabled(this.recording);
        this.btnWhere.setEnabled(true);
        boolean photo = this.photoMode;
        this.btnStart.setVisibility(photo ? 8 : 0);
        this.btnPause.setVisibility(photo ? 8 : 0);
        this.btnStop.setVisibility(photo ? 8 : 0);
        if (this.btnMode != null) {
            this.btnMode.setEnabled(!this.recording);
            this.btnMode.setVisibility(0);
        }
        if (this.btnAuto != null) {
            this.btnAuto.setVisibility(photo ? 0 : 8);
            this.btnAuto.setEnabled(photo && !this.recording);
        }
        if (this.btnShot != null) {
            this.btnShot.setVisibility(photo ? 0 : 8);
            this.btnShot.setEnabled(photo && !this.recording);
        }
        if (this.btnSavePhoto != null) {
            this.btnSavePhoto.setVisibility(photo ? 0 : 8);
            this.btnSavePhoto.setEnabled(photo && !this.recording);
        }
        if (this.btnDelPhoto != null) {
            this.btnDelPhoto.setVisibility(photo ? 0 : 8);
            this.btnDelPhoto.setEnabled(photo && !this.recording);
        }
        if (this.btnSharePhoto != null) {
            this.btnSharePhoto.setVisibility(photo ? 0 : 8);
            this.btnSharePhoto.setEnabled(photo && !this.recording);
        }
        if (this.shotResultView != null) {
            this.shotResultView.setVisibility(photo ? 0 : 8);
        }
        if (this.btnAnotherPhoto != null) {
            this.btnAnotherPhoto.setVisibility(photo ? 0 : 8);
            this.btnAnotherPhoto.setEnabled(photo && !this.recording);
        }
        if (this.btnNamePhoto != null) {
            this.btnNamePhoto.setVisibility(photo ? 0 : 8);
            this.btnNamePhoto.setEnabled(photo && !this.recording);
        }
        if (this.btnShareRec != null) {
            this.btnShareRec.setVisibility(photo ? 8 : 0);
            this.btnShareRec.setEnabled(!photo && !this.recording);
        }
        updateModeLabels();
        android.widget.Button button2 = this.btnDiagnose;
        if (button2 != null) {
            button2.setEnabled(true);
        }
        this.quality.setEnabled(!this.recording);
        this.repeatSpinner.setEnabled(!this.recording);
        this.soundBox.setEnabled(!this.recording);
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.appPaused = true;
        if (this.loudMode && this.savedMusicVolume >= 0) {
            try {
                android.media.AudioManager audio = (android.media.AudioManager) getSystemService("audio");
                if (audio != null) {
                    audio.setStreamVolume(3, this.savedMusicVolume, 0);
                }
            } catch (java.lang.Throwable th) {
            }
        }
        stopOffCue();
        stopBeep();
        try {
            if (this.prefs != null && this.prefs.getBoolean("vibrate", true) != this.vibrateOn) {
                this.prefs.edit().putBoolean("vibrate", this.vibrateOn).commit();
                this.logEvent("vibration setting written on pause: " + this.vibrateOn);
            }
        } catch (java.lang.Throwable th0) {
        }
        if (this.recording) {
            stopRecording();
        }
        releaseCamera();
    }

    @Override // android.app.Activity
    public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        try {
            int action = event.getActionMasked();
            long now = android.os.SystemClock.uptimeMillis();
            if (action == 0 || action == 2) {
                this.touchQuietUntil = now + 2500L;
            } else if (action == 1 || action == 3) {
                this.touchQuietUntil = now + 800L;
            }
        } catch (java.lang.Throwable th) {
        }
        return super.dispatchTouchEvent(event);
    }

    private void readAccessibility() {
        try {
            android.view.accessibility.AccessibilityManager manager = (android.view.accessibility.AccessibilityManager) getSystemService("accessibility");
            if (manager != null) {
                this.touchExploration = manager.isTouchExplorationEnabled();
            }
        } catch (java.lang.Throwable th) {
            this.touchExploration = false;
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.appPaused = false;
        applyLoud();
        readAccessibility();
        if (this.surfaceReady && !this.cameraOpen) {
            openCamera();
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        this.finished = true;
        stopOffCue();
        stopBeep();
        this.ui.removeCallbacksAndMessages(null);
        releaseToneTracks();
        try {
            android.media.AudioManager audioManager = (android.media.AudioManager) getSystemService("audio");
            if (audioManager != null && this.audioDeviceCallback != null) {
                audioManager.unregisterAudioDeviceCallback(this.audioDeviceCallback);
                this.audioDeviceCallback = null;
            }
        } catch (java.lang.Throwable thAudio) {
        }
        this.ui.removeCallbacks(this.repeatTick);
        android.os.HandlerThread handlerThread = this.bgThread;
        if (handlerThread != null) {
            handlerThread.quitSafely();
            this.bgThread = null;
        }
        this.detectPool.shutdownNow();
        this.segPool.shutdownNow();
        android.speech.tts.TextToSpeech textToSpeech = this.tts;
        if (textToSpeech != null) {
            textToSpeech.stop();
            this.tts.shutdown();
        }
    }
}
