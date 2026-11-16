# Carte du code (générée par `tools/carte_du_code.py` — ne pas éditer à la main)

Pour lire une fonction : `Read` avec `offset` = ligne et `limit` ≈ 60, plutôt que le fichier entier.
Les fichiers `app/` ne se compilent que sur GitHub Actions.

- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/AnswerMatcher.kt` (132 l.) — AnswerMatcher:14
- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/ArabicScript.kt` (98 l.) — ArabicScript:6
- `core/src/main/kotlin/io/github/leroyjg/arabe/arabic/Markup.kt` (64 l.) — Markup:7
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Audio.kt` (87 l.) — AudioNeed:7, Audio:9
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/ContentLoader.kt` (130 l.) — ContentSource:8, FileContentSource:16, ContentIssue:28, Course:32, Level:57, Chapter:61, Activity:72, LoadResult:82, ContentLoader:85
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/CourseIndex.kt` (89 l.) — Position:6, CourseIndex:16
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Icons.kt` (22 l.) — Icons:7
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Immersion.kt` (89 l.) — InstructionSetting:4, InstructionStyle:16, Immersion:46
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Model.kt` (458 l.) — CourseFile:12, Voice:22, LevelFile:25, ChapterFile:34, BiText:48, Section:51, ItemKind:59, Gender:65, Item:71, ActivityType:93, ActivityFile:111, ScreenContext:122, Txt:130, Screen:133, Exercise:138, PresentScreen:152, TipScreen:156, McqMode:159, McqScreen:168, MatchMode:180, MatchScreen:188, Gap:199, FillGapScreen:203, OrderScreen:217, TypingAsk:230, TypingScreen:238, Statement:252, TrueFalseScreen:256, QuestionScreen:268, MultiScreen:287, SortCard:304, SortScreen:314, SpotScreen:327, BuildScreen:341, MemoryMode:352, MemoryScreen:360, Speaker:371, DialogueLine:374, DialogueScreen:378, Block:387, ParagraphBlock:391, ExampleBlock:395, TableBlock:399, NoteTone:402, NoteBlock:418, CompareRow:422, CompareBlock:426, Part:430, BreakdownBlock:435, ResumeBlock:443, RappelBlock:453, GalleryBlock:458
- `core/src/main/kotlin/io/github/leroyjg/arabe/content/Validator.kt` (679 l.) — ValidationReport:7, Validator:22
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
- `app/src/main/java/io/github/leroyjg/arabe/MainActivity.kt` (107 l.) — MainActivity:32, MainRoute:77, ActivityRoute:80, ReviewRoute:84, AppNavHost:87
- `app/src/main/java/io/github/leroyjg/arabe/audio/AudioPlayer.kt` (157 l.) — Sound:22, AudioPlayer:31, PhoneSpeech:89
- `app/src/main/java/io/github/leroyjg/arabe/audio/SoundEffects.kt` (72 l.) — SoundEffects:17, Haptics:55, rememberHaptics:68
- `app/src/main/java/io/github/leroyjg/arabe/data/Backup.kt` (120 l.) — BackupFile:11, BackupResult:22, BackupCard:34, BackupLog:47, BackupSaved:50, BackupManager:53
- `app/src/main/java/io/github/leroyjg/arabe/data/ContentRepository.kt` (52 l.) — AssetContentSource:19, ContentState:29, ContentRepository:36
- `app/src/main/java/io/github/leroyjg/arabe/data/ProgressDatabase.kt` (127 l.) — ActivityResultEntity:29, CompletionRow:42, ProgressDao:49, ProgressDatabase:84, ProgressRepository:96
- `app/src/main/java/io/github/leroyjg/arabe/data/ReviewDatabase.kt` (227 l.) — ReviewCardEntity:39, ReviewLogEntity:53, SavedItemEntity:65, ReviewDao:71, ReviewDatabase:128, ReviewCardEntity.toCard:139, ReviewCard.toEntity:146, ReviewRepository:159
- `app/src/main/java/io/github/leroyjg/arabe/data/Settings.kt` (99 l.) — ThemeMode:9, Settings:12, SettingsRepository:36
- `app/src/main/java/io/github/leroyjg/arabe/ui/Common.kt` (70 l.) — WithContent:37, ActivityType.label:54, ActivityType.icon:64
- `app/src/main/java/io/github/leroyjg/arabe/ui/Decor.kt` (95 l.) — AppIcons:30, DrawScope.eightPointStar:57, MasteryBars:78
- `app/src/main/java/io/github/leroyjg/arabe/ui/GenderTag.kt` (78 l.) — GenderIcons:31, GenderTag:56
- `app/src/main/java/io/github/leroyjg/arabe/ui/IconImages.kt` (98 l.) — IconImages:7
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/ActivityScreen.kt` (741 l.) — ReviewKind:133, ActivityScreen:140, ReviewSessionScreen:184, ReviewPlanHolder:246, planReview:248, NothingToReview:282, Player:296, PlayerTopBar:351, ComboSlot:370, ComboBadge:380, ScreenBody:399, BottomArea:434, BigButton:479, FeedbackPanel:490, EndScreen:574, StatTile:720, NoVoiceWarning:732
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Celebration.kt` (73 l.) — Piece:18, Confetti:32
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Games.kt` (408 l.) — SortContent:77, sortSound:168, SortCardText:175, CategoryLabel:184, SpotContent:193, BuildContent:232, MemoryContent:302, MemoryTile:361
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/InstructionLine.kt` (155 l.) — InstructionLine:61, ExplicitInstruction:77, ArabicInstruction:88, HintLine:119, StatementHintLine:141
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/PlayerViewModel.kt` (499 l.) — Feedback:54, SessionKind:72, ActivityResult:79, PlayerViewModel:119
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/ScreenContents.kt` (1006 l.) — Playback:104, Instruction:110, AutoPlay:116, SpokenArabic:128, PresentContent:138, WordRelations:188, RelationCard:213, InfoCard:245, TipContent:258, RappelView:280, ResumeView:303, NoteBox:329, CompareView:355, CompareSide:375, BreakdownView:391, GalleryView:423, ExampleCard:450, TipTable:469, TableRow:478, ContextView:499, DialogueReminder:517, playLines:533, DialogueContent:548, DialogueLines:576, McqContent:612, choiceState:650, QuestionContent:660, MultiContent:681, TxtView:706, TrueFalseContent:718, TypingContent:750, FillGapContent:813, RtlFlow:856, OrderContent:869, MatchContent:908, matchState:971, MatchTile:979, AnswerMatcher.Remark.label:1001
- `app/src/main/java/io/github/leroyjg/arabe/ui/activity/Widgets.kt` (184 l.) — SpeakerButton:62, ContentIcon:76, ChoiceState:82, ChoiceCard:85, Modifier.answerAnimation:121, TokenChip:148, BigPlayButton:175
- `app/src/main/java/io/github/leroyjg/arabe/ui/home/HomeScreen.kt` (650 l.) — levelOf:94, LearnScreen:102, LevelHeader:181, LevelBadge:252, durationText:262, ProgressWithBadge:274, LevelSoon:301, ChapterCard:336, ChapterRing:416, ChapterPath:449, LessonRow:505, LessonNode:540, TypePill:586, NextPill:598, CheckpointCard:610
- `app/src/main/java/io/github/leroyjg/arabe/ui/main/MainScreen.kt` (100 l.) — Tab:37, MainScreen:45
- `app/src/main/java/io/github/leroyjg/arabe/ui/review/ReviewScreen.kt` (750 l.) — VocabularyFilter:110, ReviewScreen:126, WordEntry:212, VocabularyTab:215, normalize:344, DueBanner:348, ChartEntry:364, MasteryChart:368, Hatching:410, SavedRow:423, WordRow:444, nextReviewText:533, WordThumb:544, NewChip:564, StartButton:571, EmptyState:585, GrammarTab:600, topicSummary:679, TopicRow:682, TopicSheet:703
- `app/src/main/java/io/github/leroyjg/arabe/ui/settings/SettingsScreen.kt` (355 l.) — SettingsScreen:67, Section:294, SwitchRow:309, <T>:323, ActionRow:341, InfoRow:350
- `app/src/main/java/io/github/leroyjg/arabe/ui/text/ArabicText.kt` (139 l.) — ReadingPrefs:30, displayArabic:40, ArabicText:48, arabicStyle:67, frenchSpacing:85, richText:90, RichText:112
- `app/src/main/java/io/github/leroyjg/arabe/ui/theme/Theme.kt` (157 l.) — Brand:28, AppColors:36, ArabeTheme:144, AppTheme:154
