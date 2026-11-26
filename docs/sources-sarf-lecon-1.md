# Ṣarf 1, leçon 1 : introduction au ṣarf (`sarf-1/l01`)

Nouveau niveau `sarf-1` (« Ṣarf 1 : la morphologie »), ajouté à la fin de `course.json` (après `medine-t4`).
Support : un PDF de 20 diapositives du professeur (« Livre de Médine, tome 3 — الصَّرْفُ, Introduction »),
non versionné (droits d'auteur). Tout le contenu des tomes 1 à 4 est considéré comme enseigné.

## Ce que dit le PDF

1. Définitions : `النَّحْوُ عِلْمٌ يُعْرَفُ بِهِ أَحْوَالُ أَوَاخِرِ الْكَلِمَاتِ` ; `الصَّرْفُ عِلْمٌ يُعْرَفُ بِهِ أَحْوَالُ أَبْنِيَةِ الْكَلِمَةِ`.
2. Cinq différences entre les deux sciences (le ṣarf ne s'occupe ni de la terminaison, ni des noms invariables
   et des particules, ni des mots de moins de trois lettres, ni de la place du mot dans la phrase ; il s'occupe
   de la construction du mot).
3. Un même mot analysé deux fois : `زَيْدٌ فِي الْفَصْلِ` (naḥw : `مُبْتَدَأٌ مَرْفُوعٌ…` ; ṣarf : trois lettres sur `فَعْلٌ`).
4. La famille de `كَتَبَ` (huit mots, racine en bleu), `حُرُوفُ الْكَلِمَةِ` : `أَصْلٌ` / `زِيَادَةٌ`.
5. Rappel de la balance `فَعَلَ` (déjà enseignée : tome 3, chapitre 16) : `كَرُمَ = فَعُلَ`, `كَاتَبَ = فَاعَلَ`,
   `تَكَاتَبَ = تَفَاعَلَ`, `مَكْتَبٌ = مَفْعَلٌ`, `كِتَابٌ = فِعَالٌ`.
6. `الْمُجَرَّدُ` / `الْمَزِيدُ` étendus à tout mot ; les mesures fixes (construire des mots, conjuguer les verbes).
7. Tableau de vocabulaire : `مِيزَانٌ`, `وَزْنٌ`, `مُجَرَّدٌ`, `مَزِيدٌ`, `حَالٌ`, `بِنَاءٌ`.

## Choix faits

- **Niveau** : un nouveau niveau plutôt qu'un chapitre du tome 3 (l'utilisateur parle de « Sarf morphologie 1 » ;
  le ṣarf forme une série à part). Palier d'immersion 7, comme la fin du tome 4. `tools/consignes_arabes.py`
  considère tout le lexique des tomes comme enseigné pour un niveau qui ne commence pas par `medine`.
- **Cartes nouvelles (4)** : `w:sarf-2` (`الصَّرْفُ` « la morphologie » ; `w:sarf` est `الصَّرْفُ` « le tanwin »,
  tome 4, chapitre 17), `w:bina-2` (`بِنَاءٌ` « une construction » ; `w:bina` est `الْبِنَاءُ` « l'invariabilité »),
  `w:ziyada` (`زِيَادَةٌ`), `w:istaktaba` (`اِسْتَكْتَبَ`, de la famille de `كَتَبَ`). Les autres mots du tableau
  existaient déjà (`w:mizan`, `w:wazn`, `w:mujarrad`, `w:mazid-fih`, `w:hal`, `w:asl`, `w:nahw`) : réutilisés sans carte.
- **Rappels** : la balance (`revue-1`) et les définitions du dépouillé et de l'augmenté (blocs `rappel`, phrases du
  professeur au tome 3).
- **Fautes du PDF corrigées** : `عَلَى وَزْنِ فَعْلٌ` → `عَلَى وَزْنِ فَعْلٍ` (génitif après `وَزْنِ`).
- **Exemple remplacé** : `أَبْنِيَةُ الأَفْعَالِ عَلَى ثَلَاثَةِ أَحْرُفٍ` (incomplet : il existe des verbes de quatre
  lettres) devient `لِلْأَفْعَالِ أَبْنِيَةٌ كَثِيرَةٌ`.
- `الْخُضَرِيُّ` (le marchand de légumes, exemple de `مِيزَانٌ`) est glosé dans l'astuce, sans carte.
- **Explications d'oral ajoutées** (règles classiques certaines) : un mot de deux lettres est étudié par le ṣarf s'il
  a perdu une lettre de sa racine (`قُلْ`, `يَدٌ`) ; le ṣarf n'étudie pas non plus les verbes figés (`لَيْسَ`, `عَسَى`) ;
  le tanwin n'est pas une lettre du mot ; les mesures fixes valent pour le verbe sain (`قَالَ` → `قَائِلٌ`).
- Les consignes nouvelles (« Touche le mot que le ṣarf n'étudie pas. »…) restent en français.
