# Carte du code (générée par `tools/carte_du_code.py` — ne pas éditer à la main)

Pour lire une fonction : `Read` avec `offset` = ligne et `limit` ≈ 60, plutôt que le fichier entier.
Les fichiers `app/` ne se compilent que sur GitHub Actions.

- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/AnswerMatcher.kt` (132 l.) — AnswerMatcher:14
- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/ArabicScript.kt` (98 l.) — ArabicScript:6
- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/Markup.kt` (64 l.) — Markup:7
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Audio.kt` (85 l.) — AudioNeed:7, Audio:9
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/ContentLoader.kt` (130 l.) — ContentSource:8, FileContentSource:16, ContentIssue:28, Course:32, Level:57, Chapter:61, Activity:72, LoadResult:82, ContentLoader:85
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/CourseIndex.kt` (89 l.) — Position:6, CourseIndex:16
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Icons.kt` (22 l.) — Icons:7
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Immersion.kt` (61 l.) — InstructionSetting:4, InstructionStyle:16, Immersion:38
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Model.kt` (454 l.) — CourseFile:12, Voice:22, LevelFile:25, ChapterFile:34, BiText:48, Section:51, ItemKind:59, Gender:65, Item:71, ActivityType:89, ActivityFile:107, ScreenContext:118, Txt:126, Screen:129, Exercise:134, PresentScreen:148, TipScreen:152, McqMode:155, McqScreen:164, MatchMode:176, MatchScreen:184, Gap:195, FillGapScreen:199, OrderScreen:213, TypingAsk:226, TypingScreen:234, Statement:248, TrueFalseScreen:252, QuestionScreen:264, MultiScreen:283, SortCard:300, SortScreen:310, SpotScreen:323, BuildScreen:337, MemoryMode:348, MemoryScreen:356, Speaker:367, DialogueLine:370, DialogueScreen:374, Block:383, ParagraphBlock:387, ExampleBlock:391, TableBlock:395, NoteTone:398, NoteBlock:414, CompareRow:418, CompareBlock:422, Part:426, BreakdownBlock:431, ResumeBlock:439, RappelBlock:449, GalleryBlock:454
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Validator.kt` (674 l.) — ValidationReport:7, Validator:22
- `core/src/main/kotlin/io/github/leroyjg/arabe/engine/ActivitySession.kt` (73 l.) — Outcome:10, ActivitySession:29
- `core/src/main/kotlin/io/github/leroyjg/arabe/engine/CourseProgress.kt` (41 l.) — LessonState:9, CourseProgress:17
- `core/src/main/kotlin/io/github/leroyjg/arabe/engine/Exercises.kt` (197 l.) — PreparedExercise:26, PreparedMcq:28, PreparedMatch:33, PreparedFillGap:37, PreparedOrder:51, PreparedTyping:56, PreparedTrueFalse:60, PreparedQuestion:64, PreparedMulti:71, PreparedSort:78, PreparedSpot:82, PreparedBuild:88, MemoryCard:97, MemoryFace:99, PreparedMemory:101, ExerciseFactory:107
- `core/src/main/kotlin/io/github/leroyjg/arabe/engine/TestScoring.kt` (45 l.) — TestScoring:14
- `core/src/main/kotlin/io/github/leroyjg/arabe/engine/TimeEstimate.kt` (55 l.) — TimeEstimate:28
- `core/src/main/kotlin/io/github/leroyjg/arabe/review/Fsrs.kt` (116 l.) — Grade:10, Memory:30, Fsrs:42
- `core/src/main/kotlin/io/github/leroyjg/arabe/review/ReviewCard.kt` (103 l.) — CardKind:4, ReviewCard:21, Mastery:33, ReviewScheduler:45
- `core/src/main/kotlin/io/github/leroyjg/arabe/review/ReviewPlanner.kt` (222 l.) — ReviewExercise:19, GradedKey:22, Completion:25, ReviewRules:28, ReviewPlanner:100
- `core/src/main/kotlin/io/github/leroyjg/arabe/tools/ContentTool.kt` (84 l.) — main:17, courseDirs:29, audioRoot:32, validate:34, ManifestEntry:57, audioManifest:65
- `app/src/main/java/io/github/leroyjg/arabe/ArabeApp.kt` (35 l.) — ArabeApp:16, AppContainer:27
- `app/src/main/java/io/github/leroyjg/arabe/MainActivity.kt` (105 l.) — MainActivity:32, MainRoute:77, ActivityRoute:80, ReviewRoute:84, AppNavHost:87
- `app/src/main/java/io/github/leroyjg/arabe/audio/AudioPlayer.kt` (157 l.) — Sound:22, AudioPlayer:31, PhoneSpeech:89
- `app/src/main/java/io/github/leroyjg/arabe/audio/SoundEffects.kt` (72 l.) — SoundEffects:17, Haptics:55, rememberHaptics:68
- `app/src/main/java/io/github/leroyjg/arabe/data/Backup.kt` (120 l.) — BackupFile:11, BackupResult:22, BackupCard:34, BackupLog:47, BackupSaved:50, BackupManager:53
- `app/src/main/java/io/github/leroyjg/arabe/data/ContentRepository.kt` (52 l.) — AssetContentSource:19, ContentState:29, ContentRepository:36
- `app/src/main/java/io/github/leroyjg/arabe/data/ProgressDatabase.kt` (127 l.) — ActivityResultEntity:29, CompletionRow:42, ProgressDao:49, ProgressDatabase:84, ProgressRepository:96
- `app/src/main/java/io/github/leroyjg/arabe/data/ReviewDatabase.kt` (227 l.) — ReviewCardEntity:39, ReviewLogEntity:53, SavedItemEntity:65, ReviewDao:71, ReviewDatabase:128, ReviewCardEntity.toCard:139, ReviewCard.toEntity:146, ReviewRepository:159
- `app/src/main/java/io/github/leroyjg/arabe/data/Settings.kt` (94 l.) — ThemeMode:9, Settings:12, SettingsRepository:34
- `app/src/main/java/io/github/leroyjg/arabe/ui/Common.kt` (70 l.) — WithContent:37, ActivityType.label:54, ActivityType.icon:64
- `app/src/main/java/io/github/leroyjg/arabe/ui/Decor.kt` (95 l.) — AppIcons:30, DrawScope.eightPointStar:57, MasteryBars:78
- `app/src/main/java/io/github/leroyjg/arabe/ui/GenderTag.kt` (78 l.) — GenderIcons:31, GenderTag:56
- `app/src/main/java/io/github/leroyjg/arabe/ui/IconImages.kt` (98 l.) — IconImages:7
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/ActivityScreen.kt` (723 l.) — ReviewKind:133, ActivityScreen:140, ReviewSessionScreen:182, ReviewPlanHolder:242, planReview:244, NothingToReview:278, Player:292, PlayerTopBar:347, ComboSlot:366, ComboBadge:376, ScreenBody:395, BottomArea:430, BigButton:475, FeedbackPanel:486, EndScreen:556, StatTile:702, NoVoiceWarning:714
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Celebration.kt` (73 l.) — Piece:18, Confetti:32
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Games.kt` (406 l.) — SortContent:76, sortSound:166, SortCardText:173, CategoryLabel:182, SpotContent:191, BuildContent:230, MemoryContent:300, MemoryTile:359
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/InstructionLine.kt` (141 l.) — InstructionLine:47, ExplicitInstruction:63, ArabicInstruction:74, HintLine:105, StatementHintLine:127
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/PlayerViewModel.kt` (499 l.) — Feedback:54, SessionKind:72, ActivityResult:79, PlayerViewModel:119
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/ScreenContents.kt` (945 l.) — Playback:103, Instruction:109, AutoPlay:115, SpokenArabic:127, PresentContent:137, InfoCard:187, TipContent:200, RappelView:222, ResumeView:245, NoteBox:271, CompareView:297, CompareSide:317, BreakdownView:333, GalleryView:365, ExampleCard:392, TipTable:411, TableRow:420, ContextView:441, DialogueReminder:456, playLines:472, DialogueContent:487, DialogueLines:515, McqContent:551, choiceState:589, QuestionContent:599, MultiContent:620, TxtView:645, TrueFalseContent:657, TypingContent:689, FillGapContent:752, RtlFlow:795, OrderContent:808, MatchContent:847, matchState:910, MatchTile:918, AnswerMatcher.Remark.label:940
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Widgets.kt` (184 l.) — SpeakerButton:62, ContentIcon:76, ChoiceState:82, ChoiceCard:85, Modifier.answerAnimation:121, TokenChip:148, BigPlayButton:175
- `app/src/main/java/io/github/leroyjg/arabe/ui/home/HomeScreen.kt` (646 l.) — levelOf:94, LearnScreen:102, LevelHeader:177, LevelBadge:248, durationText:258, ProgressWithBadge:270, LevelSoon:297, ChapterCard:332, ChapterRing:412, ChapterPath:445, LessonRow:501, LessonNode:536, TypePill:582, NextPill:594, CheckpointCard:606
- `app/src/main/java/io/github/leroyjg/arabe/ui/main/MainScreen.kt` (100 l.) — Tab:37, MainScreen:45
- `app/src/main/java/io/github/leroyjg/arabe/ui/review/ReviewScreen.kt` (738 l.) — VocabularyFilter:110, ReviewScreen:126, WordEntry:212, VocabularyTab:215, normalize:344, DueBanner:348, ChartEntry:364, MasteryChart:368, Hatching:410, SavedRow:423, WordRow:444, nextReviewText:521, WordThumb:532, NewChip:552, StartButton:559, EmptyState:573, GrammarTab:588, topicSummary:667, TopicRow:670, TopicSheet:691
- `app/src/main/java/io/github/leroyjg/arabe/ui/settings/SettingsScreen.kt` (355 l.) — SettingsScreen:67, Section:294, SwitchRow:309, <T>:323, ActionRow:341, InfoRow:350
- `app/src/main/java/io/github/leroyjg/arabe/ui/text/ArabicText.kt` (139 l.) — ReadingPrefs:30, displayArabic:40, ArabicText:48, arabicStyle:67, frenchSpacing:85, richText:90, RichText:112
- `app/src/main/java/io/github/leroyjg/arabe/ui/theme/Theme.kt` (157 l.) — Brand:28, AppColors:36, ArabeTheme:144, AppTheme:154
