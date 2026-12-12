# R8 (réduction de l'APK). Règle prudente : tout le code de l'app (contenu, moteur, écrans) est gardé tel quel,
# pour qu'aucune classe lue par la sérialisation JSON ou par Room ne disparaisse ; seules les bibliothèques
# (Compose, Room, kotlinx…) sont réduites, avec les règles qu'elles fournissent elles-mêmes.
-keep class io.github.leroyjg.arabe.** { *; }
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod, RuntimeVisibleAnnotations
# Lignes des erreurs lisibles dans un rapport de plantage.
-keepattributes SourceFile, LineNumberTable
