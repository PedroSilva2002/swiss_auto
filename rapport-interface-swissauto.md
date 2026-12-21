# Rapport d’interface SwissAuto

## But de l’application et public cible

SwissAuto est une application Android de recherche et de sélection de pièces automobiles. Le parcours consiste à choisir son véhicule, trouver une pièce par catégorie ou par recherche, puis l’ajouter au panier avant de simuler une commande. L’interface en français, la marque et les prix en CHF suggèrent un public suisse romand. Faute de cahier des charges dans le projet, ce public cible est déduit de l’interface.

Le public principal semble être constitué d’automobilistes qui entretiennent leur véhicule ou préparent une réparation. Un utilisateur débutant doit pouvoir reconnaître son véhicule et comprendre le résultat du filtrage. Une personne qui connaît déjà la pièce doit pouvoir la retrouver par sa désignation, sa marque ou sa référence.

Le parcours convient à une démonstration de recherche et de commande. Pour un usage d’achat, la principale limite concerne la confiance dans la compatibilité des pièces.

## Points forts

| Zone | Ce qui fonctionne bien |
| --- | --- |
| Présentation | Le fond clair, les titres foncés et les cartes grises donnent une identité cohérente aux écrans. Le rouge signale l’action principale ou la sélection active, ce qui aide à repérer où agir. |
| Accueil | Le titre « Trouvez les pièces pour votre voiture » annonce le service immédiatement. La recherche et le choix du véhicule arrivent avant les catégories. Les pictogrammes accompagnés de libellés permettent de commencer à explorer même sans connaître de référence. |
| Navigation | Les onglets « Accueil », « Catalogue » et « Panier » restent accessibles en bas de l’écran. Les icônes sont accompagnées de texte et le libellé de l’onglet actif passe en gras. |
| Choix du véhicule | Le nom, l’année et la motorisation sont visibles. Le véhicule sélectionné reste affiché dans le catalogue, ce qui donne un repère pour interpréter les résultats. |
| Catalogue | Les cartes font ressortir le nom, la marque et le prix en CHF. Le filtre par marque et le tri par prix ou par nom aident à parcourir les résultats. Les commandes de recherche et de filtrage restent visibles pendant le défilement. |
| Panier et commande | Le compteur dans la navigation donne un retour après l’ajout. Le panier regroupe les exemplaires d’un même article, permet de retirer une ligne et affiche le total. Le récapitulatif offre une étape de relecture et un retour au panier. Lorsque le panier est vide, « Explorer le catalogue » permet de reprendre le parcours. |

## Points faibles et effets sur le parcours

| Impact | Constat | Effet pour le public cible |
| --- | --- | --- |
| Fort | **La compatibilité repose sur des données de démonstration.** Le choix du véhicule se limite à une Lexus IS F 2008 et une Toyota Corolla 2020. Les cartes Toyota indiquent « Compatibilité simulée ». Les cartes Lexus affichent une coche et le nom du véhicule sans préciser que la compatibilité est simulée. | Les propriétaires d’autres modèles ne peuvent pas filtrer les résultats pour leur véhicule. Une personne qui sélectionne la Lexus peut interpréter la coche comme une validation réelle. |
| Fort | **Les résultats vides peuvent être mal interprétés.** Avec un véhicule sélectionné, tout résultat vide affiche « Aucune pièce compatible », même lorsque la recherche ou le filtre par marque a écarté les articles. De plus, quatre des huit catégories mises en avant sont vides dans les données actuelles. | Une recherche trop précise ou une catégorie de démonstration vide peut donner l’impression qu’aucune pièce ne convient au véhicule. L’écran ne propose pas de réinitialisation directe de la recherche et des filtres. |
| Fort | **Le panier laisse poursuivre malgré une compatibilité à vérifier.** Le libellé « Vérifier compatibilité » apparaît si aucun véhicule n’est sélectionné ou si un article du panier ne correspond pas au véhicule actif. Il utilise la même coche que le libellé d’un article considéré comme compatible. Lors de l’essai sans véhicule sélectionné, la commande simulée a pu être confirmée. | La coche peut être lue comme une validation. Un article à vérifier peut passer inaperçu lors de la relecture. |
| Moyen | **Le panier affiche la quantité de chaque ligne et la corbeille retire tous les exemplaires.** Pour passer de deux exemplaires à un, il faut retirer la ligne et ajouter la pièce à nouveau depuis le catalogue. | Une erreur de quantité exige plusieurs actions et une nouvelle recherche si le catalogue a perdu ses filtres. |
| Moyen | **Le caractère simulé du paiement est annoncé après l’action.** Le récapitulatif affiche « Payer » avec le montant. La page de confirmation précise ensuite qu’il s’agit d’un paiement simulé. | Une personne qui essaie l’application peut hésiter à cliquer, faute de savoir si elle sera débitée. |
| Moyen | **La recherche par référence est peu explicite.** Le champ annonce la recherche par référence. Le filtre utilise le nom, la marque et l’identifiant interne du produit. Les cartes n’affichent aucune référence constructeur et n’ouvrent pas de fiche détaillée. La recherche exige aussi une correspondance littérale sur les accents. Par exemple, « filtre a air » ne retrouve pas « Filtre à air moteur ». | Un utilisateur qui a la pièce ou son emballage sous les yeux a peu de moyens de confirmer qu’il a trouvé le bon article. |
| Moyen | **La commande de code-barres ouvre un message demandant de saisir la référence.** Sur l’accueil, la loupe est décorative et la recherche se soumet via le clavier. | Les icônes suggèrent des actions immédiates. Il faut utiliser le clavier pour lancer la recherche depuis l’accueil, y compris après avoir tenté le code-barres. |
| Moyen | **La navigation perd le contexte du catalogue.** L’aller-retour vers le panier réinitialise la recherche, la catégorie, la marque et le tri. Si on ouvre le sélecteur de véhicule depuis le catalogue, l’onglet « Accueil » s’active. | Une personne qui compare plusieurs pièces doit refaire ses réglages après avoir consulté le panier. Dans le sélecteur, l’onglet actif laisse penser qu’elle a quitté le parcours du catalogue. |
| Moyen | **Certains contrôles et libellés sont compacts.** Les boutons « Filtres » et « Trier » font visuellement 30 dp de haut, le bouton d’ajout 34 dp, et les catégories de l’accueil ainsi que les onglets utilisent des libellés de 11 sp. Le bouton de retour du catalogue est représenté par le caractère « < » sans libellé accessible explicite dans le code. | Les commandes peuvent demander plus de précision au toucher ou être plus difficiles à identifier avec un lecteur d’écran. |

## Périmètre

Revue du code et essais sur un émulateur Android, à partir de la version `e5ccc94`. Les essais ont couvert la recherche par marque, le choix d’un véhicule, un résultat vide, l’ajout et le retrait d’articles, puis la confirmation de commande simulée. Le catalogue de démonstration contient six articles et deux véhicules. Les constats sur le public cible et l’accessibilité restent des observations d’interface, sans test avec des utilisateurs ou un lecteur d’écran.

[Accueil et navigation](app/src/main/java/com/example/swiss_auto/ui/accueil/AccueilScreen.kt) · [Catalogue](app/src/main/java/com/example/swiss_auto/ui/catalogue/CatalogueScreen.kt) · [Recherche et filtres](app/src/main/java/com/example/swiss_auto/ui/catalogue/CatalogueFiltres.kt) · [Panier](app/src/main/java/com/example/swiss_auto/ui/panier/PanierScreen.kt) · [Données du catalogue](app/src/main/assets/products.json)
