# « الصَّرْفُ • Morphologie 1 », chapitre 1 : le sarf et la balance des mots (`sarf-1/l01`)

Cours bonus `sarf-1` (plan, décisions de l'utilisateur et état : `docs/sarf1-vue-densemble.md`), partie 1 du cours
« Introduction au sarf » du professeur. Support : un PDF de 20 diapositives (en-tête « Livre de Médine, tome 3 »,
modèle de page réutilisé), non versionné (droits d'auteur). Tout le contenu des tomes 1 à 4 est considéré comme enseigné.

## Ce que dit le PDF

1. Définitions : `النَّحْوُ عِلْمٌ يُعْرَفُ بِهِ أَحْوَالُ أَوَاخِرِ الْكَلِمَاتِ` ; `الصَّرْفُ عِلْمٌ يُعْرَفُ بِهِ أَحْوَالُ أَبْنِيَةِ الْكَلِمَةِ`.
2. Cinq différences entre les deux sciences (le sarf ne s'occupe ni de la terminaison, ni des noms invariables
   et des particules, ni des mots de moins de trois lettres, ni de la place du mot dans la phrase ; il s'occupe
   de la construction du mot).
3. Un même mot analysé deux fois : `زَيْدٌ فِي الْفَصْلِ` (nahw : `مُبْتَدَأٌ مَرْفُوعٌ…` ; sarf : trois lettres sur `فَعْلٌ`).
4. La famille de `كَتَبَ` (huit mots, racine en bleu), `حُرُوفُ الْكَلِمَةِ` : `أَصْلٌ` / `زِيَادَةٌ`.
5. Rappel de la balance `فَعَلَ` (déjà enseignée : tome 3, chapitre 16) : `كَرُمَ = فَعُلَ`, `كَاتَبَ = فَاعَلَ`,
   `تَكَاتَبَ = تَفَاعَلَ`, `مَكْتَبٌ = مَفْعَلٌ`, `كِتَابٌ = فِعَالٌ`.
6. `الْمُجَرَّدُ` / `الْمَزِيدُ` étendus à tout mot ; les mesures fixes (construire des mots, conjuguer les verbes).
7. Tableau de vocabulaire : `مِيزَانٌ`, `وَزْنٌ`, `مُجَرَّدٌ`, `مَزِيدٌ`, `حَالٌ`, `بِنَاءٌ`.

## Choix faits

- **Écran d'ouverture « Le sarf, c'est quoi ? »** (`vocab-1#1`, 25 décembre, demande de l'utilisateur, texte et dessin validés par lui) : il
  remplace « Une nouvelle matière : le sarf ». La science de la construction des mots, la différence avec le nahw, la racine de trois
  lettres (« la plupart ») et la famille de `كَتَبَ`, avec les traductions des cartes. Dessin `sarf` : une plante, la racine `ك ت ب` en
  or, quatre mots sur les feuilles (comme l'icône du cours).
- **Titre** : celui du plan (`tools/sarf-1_plan.json`), « Le sarf et la balance des mots », `الصَّرْفُ وَالْمِيزَانُ الصَّرْفِيُّ`
  (les deux titres de diapositives du PDF) : confirmé. Palier d'immersion 7.
- **Définition du nahw** (point 1 du § 6 de la vue d'ensemble) : lue sur le PDF : `عِلْمٌ يُعْرَفُ بِهِ أَحْوَالُ أَوَاخِرِ الْكَلِمَاتِ`
  (sans `إِعْرَابًا وَبِنَاءً`).
- **Orthographe** : « sarf » et « nahw » en français, comme dans les tomes.
- **Cartes nouvelles (4)** : `w:sarf-2` (`الصَّرْفُ` « la morphologie » ; `w:sarf` est `الصَّرْفُ` « le tanwin »,
  tome 4, chapitre 17), `w:bina-2` (`بِنَاءٌ` « une construction » ; `w:bina` est `الْبِنَاءُ` « l'invariabilité »),
  `w:ziyada` (`زِيَادَةٌ`), `w:istaktaba` (`اِسْتَكْتَبَ`, de la famille de `كَتَبَ`). Les autres mots du tableau
  existaient déjà (`w:mizan`, `w:wazn`, `w:mujarrad`, `w:mazid-fih`, `w:hal`, `w:asl`, `w:nahw`) : réutilisés sans carte.
- **Rappels** : la balance (`revue-1`) et les définitions du dépouillé et de l'augmenté (blocs `rappel`, phrases du
  professeur au tome 3).
- **Fautes du PDF corrigées** : `عَلَى وَزْنِ فَعْلٌ` → `عَلَى وَزْنِ فَعْلٍ` (génitif après `وَزْنِ`) ; `مُجَرَّدٌ عِنْ زِيَادَةٍ` → `عَنْ`.
- **Exemple remplacé** : `أَبْنِيَةُ الأَفْعَالِ عَلَى ثَلَاثَةِ أَحْرُفٍ` (incomplet : il existe des verbes de quatre
  lettres) devient `لِلْأَفْعَالِ أَبْنِيَةٌ كَثِيرَةٌ`.
- `الْخُضَرِيُّ` (le marchand de légumes, exemple de `مِيزَانٌ`) est glosé dans l'astuce, sans carte.
- **Explications d'oral ajoutées** (règles classiques certaines) : un mot de deux lettres est étudié par le sarf s'il
  a perdu une lettre de sa racine (`قُلْ`, `يَدٌ`) ; le sarf n'étudie pas non plus les verbes figés (`لَيْسَ`, `عَسَى`) ;
  le tanwin n'est pas une lettre du mot ; les mesures fixes valent pour le verbe sain (`قَالَ` → `قَائِلٌ`).
- Les consignes nouvelles (« Touche le mot que le sarf n'étudie pas. »…) restent en français.
- **Relecture** (trois relecteurs) : une erreur trouvée et corrigée : « chaque lettre ajoutée reste telle quelle dans
  la mesure » est faux pour une lettre de la racine redoublée (`كَسَّرَ` = `فَعَّلَ`, `اِحْمَرَّ` = `اِفْعَلَّ`) ; note ajoutée.
  Améliorations reprises : réponses complètes acceptées (`كَاتِبٌ عَلَى وَزْنِ فَاعِلٍ`), note du verbe creux reformulée
  (la mesure reste `فَاعِلٌ`), distracteurs de `بِنَاءٌ` plus éloignés, `وَزْنٌ` « une mesure (un modèle) ».
  Non repris : les noms étrangers parmi ce que le sarf n'étudie pas (la liste varie selon les manuels).
