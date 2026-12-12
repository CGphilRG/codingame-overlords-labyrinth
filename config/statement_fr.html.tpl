<!-- LEAGUES level1 level2 level3 -->
<div id="statement_back" class="statement_back" style="display:none"></div>
<div class="statement-body">
  <!-- LEAGUE ALERT -->
  <div style="color: #7cc576; background-color: rgba(124, 197, 118,.1); padding: 20px; margin-bottom: 15px; text-align: left">
    <!-- BEGIN level1 -->
    <p style="margin-bottom: 0"><b>Ligue Bois 3 :</b> Dépensez vos Gemmes d'Énergie pour invoquer des serviteurs <b>HOUND</b> et <b>GUARD</b> sur vos Pentagrammes et activez chaque serviteur une fois par tour. De nouvelles classes et la Frénésie se débloquent dans les ligues supérieures.</p>
    <!-- END -->
    <!-- BEGIN level2 -->
    <p style="margin-bottom: 0"><b>Ligue Bois 2 :</b> Les spectres à distance <b>WRAITH</b> (<const>16</const> PV, <const>7</const> ATQ, portée <const>2</const>) sont désormais débloqués à l'invocation !</p>
    <!-- END -->
    <!-- BEGIN level3 -->
    <p style="margin-bottom: 0"><b>Ligue Bois 1 :</b> La <b>Frénésie (Double-Activation)</b> est débloquée ! Vous pouvez activer un même serviteur jusqu'à <b>2 fois par tour</b> (coût <const>1</const> Gemme pour la 1re activation, <const>2</const> Gemmes pour la 2e).</p>
    <!-- END -->
  </div>

  <!-- GOAL -->
  <div class="statement-section statement-goal">
    <h1><span class="icon icon-goal">&nbsp;</span><span>Objectif</span></h1>
    <div class="statement-goal-content">
      Duel tactique asymétrique inspiré du plateau d'Overlord de <i>Conan: Book of Skelos</i> et du <i>Labyrinthe de Nerdna</i>. Répartissez vos <b>Gemmes d'Énergie</b> à chaque tour entre l'invocation de serviteurs sur les <b>Pentagrammes</b> et l'activation de vos légions pour détruire le <b>Sanctuaire (Sanctum)</b> de l'Overlord rival !
    </div>
  </div>

  <!-- RULES -->
  <div class="statement-section statement-rules">
    <h1><span class="icon icon-rules">&nbsp;</span><span>Règles</span></h1>
    <div class="statement-rules-content">
      <p>La bataille se déroule dans un labyrinthe à symétrie centrale (rotationnelle) de dimensions impaires (<const>9</const>&times;<const>9</const> à <const>13</const>&times;<const>13</const>) entouré de murs extérieurs sur ses quatre côtés. Les coordonnées suivent la convention standard : <var>x</var> augmente vers la droite, <var>y</var> vers le bas, avec <const>(0, 0)</const> en haut à gauche.</p>
      <p>Le labyrinthe comporte <const>5</const> Pentagrammes d'Invocation, dont <const>2</const> servent également de Sanctuaires d'Overlord. Chaque Sanctuaire possède <const>40</const> Points de Vie (PV) et se trouve en <const>(1, height/2)</const> et <const>(width&minus;2, height/2)</const>. Les <const>3</const> autres Pentagrammes sont répartis équitablement au centre et sur une paire symétrique de flancs.</p>
      <p>Toutes les cases sont praticables, y compris les deux Sanctuaires. Les arêtes entre cases peuvent contenir des <b>cloisons fines</b> bloquant <b>uniquement les déplacements</b> ; la portée des attaques utilise la distance de Manhattan et ignore les cloisons fines.</p>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">Gemmes d'Énergie &amp; Légions de Serviteurs</h3>
      <p>Au début de chaque tour, chaque Overlord reçoit une réserve de <b>Gemmes d'Énergie</b> égale à <const>9</const> &minus; <var>leagueLevel</var> + nombre de Pentagrammes contrôlés. Les Gemmes non dépensées ne sont pas conservées d'un tour à l'autre.</p>
      <p>Les ordres d'une ligne de sortie sont traités séquentiellement de gauche à droite. Vous pouvez émettre plusieurs commandes au cours d'un même tour tant que vous disposez d'assez de Gemmes pour couvrir leurs coûts.</p>
      <p>Ici, <b>ATQ</b> désigne les dégâts infligés par chaque attaque contre un serviteur ennemi ou contre le Sanctuaire adverse :</p>
      <ul>
        <li><b><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var> :</b> Invoque un nouveau serviteur sur un Pentagramme libre que vous contrôlez :
          <ul>
            <li><b><const>HOUND</const></b> (Coût <const>2</const> Gemmes, <const>12</const> PV, <const>6</const> ATQ, Vitesse <const>2</const>, Portée <const>1</const>) : Molosse rapide.</li>
            <li><b><const>GUARD</const></b> (Coût <const>3</const> Gemmes, <const>24</const> PV, <const>8</const> ATQ, Vitesse <const>1</const>, Portée <const>1</const>) : Squelette lourd blindé.</li>
            <!-- BEGIN level2 -->
            <li class="statement-new-league-rule"><b><const>WRAITH</const></b> (Coût <const>4</const> Gemmes, <const>16</const> PV, <const>7</const> ATQ, Vitesse <const>1</const>, Portée <const>2</const>) : Spectre attaquant à distance.</li>
            <!-- END -->
            <!-- BEGIN level3 -->
            <li><b><const>WRAITH</const></b> (Coût <const>4</const> Gemmes, <const>16</const> PV, <const>7</const> ATQ, Vitesse <const>1</const>, Portée <const>2</const>) : Spectre attaquant à distance.</li>
            <!-- END -->
          </ul>
          <p>Tenter d'invoquer plusieurs serviteurs sur un même Pentagramme durant un tour n'invoque que le premier et ignore les suivants.</p>
        </li>
        <!-- BEGIN level1 -->
        <li><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Coût <const>1</const> Gemme, max <const>1</const> activation/tour par serviteur) :</b> Déplace n'importe quel serviteur vous appartenant jusqu'à sa <b>Vitesse</b> pas orthogonaux le long d'un plus court chemin vers (<var>targetX</var>, <var>targetY</var>).
          <p>Les serviteurs invoqués durant le tour courant ne peuvent pas être activés avant le tour suivant.</p>
          <p>Si deux serviteurs tentent d'entrer sur la même case ou d'échanger leurs positions, ou si un serviteur tente d'entrer sur une case occupée par un serviteur immobile, ces mouvements sont annulés.</p>
        </li>
        <!-- END -->
        <!-- BEGIN level2 -->
        <li><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Coût <const>1</const> Gemme, max <const>1</const> activation/tour par serviteur) :</b> Déplace n'importe quel serviteur vous appartenant jusqu'à sa <b>Vitesse</b> pas orthogonaux le long d'un plus court chemin vers (<var>targetX</var>, <var>targetY</var>).
          <p>Les serviteurs invoqués durant le tour courant ne peuvent pas être activés avant le tour suivant.</p>
          <p>Si deux serviteurs tentent d'entrer sur la même case ou d'échanger leurs positions, ou si un serviteur tente d'entrer sur une case occupée par un serviteur immobile, ces mouvements sont annulés.</p>
        </li>
        <!-- END -->
        <!-- BEGIN level3 -->
        <li class="statement-new-league-rule"><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Frénésie : jusqu'à <const>2</const> activations/tour par serviteur &mdash; coût <const>1</const> Gemme la 1re, <const>2</const> Gemmes la 2e) :</b> Déplace n'importe quel serviteur vous appartenant jusqu'à sa <b>Vitesse</b> pas orthogonaux le long d'un plus court chemin vers (<var>targetX</var>, <var>targetY</var>).
          <p>Les serviteurs invoqués durant le tour courant ne peuvent pas être activés avant le tour suivant.</p>
          <p>Si deux serviteurs tentent d'entrer sur la même case ou d'échanger leurs positions, ou si un serviteur tente d'entrer sur une case occupée par un serviteur immobile, ces mouvements sont annulés.</p>
        </li>
        <!-- END -->
      </ul>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">Ordre de Résolution du Tour &amp; Score</h3>
      <ol>
        <li><b>Résolution des commandes :</b> Les commandes <action>SUMMON</action> et <action>ACTIVATE</action> (ainsi que <action>MSG</action>) des deux Overlords sont résolues simultanément. Dans un même tour, les déplacements <action>ACTIVATE</action> s'exécutent simultanément pas à pas avant le placement des serviteurs <action>SUMMON</action> sur les Pentagrammes libres contrôlés.</li>
        <li><b>Capture des Pentagrammes :</b> Un serviteur occupant un Pentagramme à la fin de la phase précédente le capture pour son propriétaire ; un simple passage ne suffit pas. Une fois capturé, le Pentagramme reste sous son contrôle même si le serviteur s'éloigne ou meurt, jusqu'à ce qu'un serviteur ennemi s'y arrête et transfère le contrôle.</li>
        <!-- BEGIN level1 -->
        <li><b>Attaques simultanées :</b> Chaque serviteur vivant (y compris les serviteurs non activés ou invoqués ce tour-ci) attaque automatiquement une fois de façon <b>simultanée</b> ; tous restent capables d'attaquer même s'ils sont tués durant cette phase, car tous les retraits ont lieu à la phase suivante.
          <ul>
            <li>Si le Sanctuaire adverse se trouve à distance de Manhattan &le; <b>Portée</b> (<const>1</const>, y compris <const>0</const> sur sa case et sans être bloqué par les cloisons fines), le serviteur frappe le Sanctuaire pour <b>ATQ</b> dégâts et son propriétaire reçoit <b>+<const>2 &times; ATQ</const> points</b>.</li>
            <li>Sinon, il attaque le serviteur ennemi le plus faible (PV actuels les plus bas ; égalité départagée par le plus petit <var>minionId</var>) à distance de Manhattan &le; <b>Portée</b> (<const>1</const>) pour <b>ATQ</b> dégâts.</li>
          </ul>
        </li>
        <!-- END -->
        <!-- BEGIN level2 level3 -->
        <li><b>Attaques simultanées :</b> Chaque serviteur vivant (y compris les serviteurs non activés ou invoqués ce tour-ci) attaque automatiquement une fois de façon <b>simultanée</b> ; tous restent capables d'attaquer même s'ils sont tués durant cette phase, car tous les retraits ont lieu à la phase suivante.
          <ul>
            <li>Si le Sanctuaire adverse se trouve à distance de Manhattan &le; <b>Portée</b> (<const>1</const> pour <const>HOUND</const>/<const>GUARD</const>, <const>2</const> pour <const>WRAITH</const>, y compris <const>0</const> sur sa case et sans être bloqué par les cloisons fines), le serviteur frappe le Sanctuaire pour <b>ATQ</b> dégâts et son propriétaire reçoit <b>+<const>2 &times; ATQ</const> points</b>.</li>
            <li>Sinon, il attaque le serviteur ennemi le plus faible (PV actuels les plus bas ; égalité départagée par le plus petit <var>minionId</var>) à distance de Manhattan &le; <b>Portée</b> pour <b>ATQ</b> dégâts.</li>
          </ul>
        </li>
        <!-- END -->
        <li><b>Éliminations :</b> Après résolution de toutes les attaques, chaque serviteur dont les PV &le; <const>0</const> est retiré et l'Overlord adverse reçoit <b>+<const>5</const> points</b> par élimination.</li>
        <li><b>Points de contrôle :</b> Chaque Overlord gagne <b>+<const>2</const> points</b> par tour par Pentagramme qu'il contrôle.</li>
        <li><b>Vérification des Sanctuaires :</b> Les deux Sanctuaires sont vérifiés en fin de résolution complète du tour. Si un seul Sanctuaire atteint <const>0</const> PV, le survivant reçoit <b>+<const>50</const> points</b> et gagne immédiatement. Si les deux Sanctuaires tombent à <const>0</const> PV lors du même tour, la partie s'arrête sans bonus de victoire et l'Overlord au score le plus élevé l'emporte (égalité sinon).</li>
      </ol>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">Commandes Invalides &amp; Inexécutables</h3>
      <ul>
        <li>Les <b>commandes invalides</b> ne respectent pas la syntaxe attendue (sortie vide, segment vide autour de <const>;</const>, nom d'action inconnu, mauvais nombre d'arguments, identifiant ou coordonnée non entier, ou <var>TYPE</var> inconnu). Une commande invalide disqualifie immédiatement votre Overlord (le score devient <const>-1</const>) et termine la partie.</li>
        <!-- BEGIN level1 -->
        <li>Les <b>commandes inexécutables</b> ont une syntaxe valide mais leurs conditions d'exécution ne sont pas remplies (Gemmes insuffisantes, <const>WRAITH</const> en Bois 3, <var>pentagramId</var> inconnu/non contrôlé/occupé, <var>minionId</var> inconnu ou ennemi, serviteur invoqué ce tour-ci, limite d'activations atteinte, ou coordonnées cibles hors grille). Les commandes ignorées ne consomment ni Gemmes ni quota d'activation, n'entraînent aucune pénalité, et les commandes suivantes continuent de s'exécuter.</li>
        <!-- END -->
        <!-- BEGIN level2 level3 -->
        <li>Les <b>commandes inexécutables</b> ont une syntaxe valide mais leurs conditions d'exécution ne sont pas remplies (Gemmes insuffisantes, <var>pentagramId</var> inconnu/non contrôlé/occupé, <var>minionId</var> inconnu ou ennemi, serviteur invoqué ce tour-ci, limite d'activations atteinte, ou coordonnées cibles hors grille). Les commandes ignorées ne consomment ni Gemmes ni quota d'activation, n'entraînent aucune pénalité, et les commandes suivantes continuent de s'exécuter.</li>
        <!-- END -->
      </ul>

      <div class="statement-victory-conditions">
        <div class="icon victory"></div>
        <div class="blk">
          <div class="title">Conditions de Victoire</div>
          <div class="text"><ul style="padding-bottom:0"><li>Détruire le Sanctuaire adverse tout en préservant le vôtre, ou avoir un score supérieur au terme des <const>100</const> tours (ou si les deux Sanctuaires tombent au même tour).</li></ul></div>
        </div>
      </div>
      <div class="statement-lose-conditions">
        <div class="icon lose"></div>
        <div class="blk">
          <div class="title">Conditions de Défaite</div>
          <div class="text"><ul style="padding-bottom:0"><li>Votre programme dépasse le temps imparti ou affiche une commande invalide.</li></ul></div>
        </div>
      </div>
    </div>
  </div>

  <!-- PROTOCOL -->
  <div class="statement-section statement-protocol">
    <h1><span class="icon icon-protocol">&nbsp;</span><span>Protocole du Jeu</span></h1>
    <div class="blk">
      <div class="title">Entrées d'Initialisation</div>
      <div class="text">
        <p><span class="statement-lineno">Ligne 1 :</span> 3 entiers séparés par des espaces <var>width</var>, <var>height</var> et <var>leagueLevel</var>, les dimensions du labyrinthe (<const>9</const>&ndash;<const>13</const>, impaires) et le niveau de la ligue actuelle (<const>3</const>=Bois 3, <const>2</const>=Bois 2, <const>1</const>=Bois 1).</p>
        <p><span class="statement-lineno">Ligne 2 :</span> 4 entiers séparés par des espaces <var>mySanctumX</var>, <var>mySanctumY</var>, <var>oppSanctumX</var> et <var>oppSanctumY</var>, les coordonnées de votre Sanctuaire et de celui de votre adversaire.</p>
        <p><span class="statement-lineno">Les <var>height</var> lignes suivantes :</span> une chaîne de caractères <var>row</var> de longueur <var>width</var> en hexadécimal majuscule (<const>0</const>&ndash;<const>F</const>), chaque caractère encodant les <b>cloisons fines directionnelles</b> statiques sur les bords de cette case (<const>1</const>=Nord, <const>2</const>=Est, <const>4</const>=Sud, <const>8</const>=Ouest).</p>
      </div>
    </div>
    <div class="blk">
      <div class="title">Entrées pour un Tour de Jeu</div>
      <div class="text">
        <p><span class="statement-lineno">Ligne 1 :</span> 5 entiers séparés par des espaces <var>gems</var>, <var>mySanctumHp</var>, <var>oppSanctumHp</var>, <var>myScore</var> et <var>oppScore</var>, vos Gemmes d'Énergie disponibles pour ce tour, les PV restants des deux Sanctuaires et les scores actuels des deux Overlords.</p>
        <p><span class="statement-lineno">Ligne suivante :</span> un entier <var>pentagramCount</var>, le nombre de Pentagrammes d'Invocation (<const>5</const>).</p>
        <p><span class="statement-lineno">Les <var>pentagramCount</var> lignes suivantes :</span> 4 entiers séparés par des espaces <var>pentagramId</var>, <var>px</var>, <var>py</var> et <var>owner</var> :</p>
        <ul>
          <li><var>pentagramId</var> : identifiant entier unique du Pentagramme.</li>
          <li><var>px</var>, <var>py</var> : coordonnées entières du Pentagramme.</li>
          <li><var>owner</var> : <const>-1</const> = neutre, <const>0</const> = contrôlé par vous, <const>1</const> = contrôlé par l'adversaire.</li>
        </ul>
        <p><span class="statement-lineno">Ligne suivante :</span> un entier <var>minionCount</var>, le nombre total de serviteurs vivants.</p>
        <p><span class="statement-lineno">Les <var>minionCount</var> lignes suivantes :</span> 6 valeurs séparées par des espaces <var>minionId</var>, <var>minionOwner</var>, <var>type</var>, <var>x</var>, <var>y</var> et <var>hp</var> :</p>
        <ul>
          <li><var>minionId</var> : identifiant entier unique du serviteur.</li>
          <li><var>minionOwner</var> : <const>0</const> s'il vous appartient (listés en premier), <const>1</const> s'il appartient à votre adversaire.</li>
          <!-- BEGIN level1 -->
          <li><var>type</var> : chaîne indiquant la classe du serviteur (<const>HOUND</const> ou <const>GUARD</const>).</li>
          <!-- END -->
          <!-- BEGIN level2 level3 -->
          <li><var>type</var> : chaîne indiquant la classe du serviteur (<const>HOUND</const>, <const>GUARD</const> ou <const>WRAITH</const>).</li>
          <!-- END -->
          <li><var>x</var>, <var>y</var> : coordonnées entières du serviteur.</li>
          <li><var>hp</var> : PV actuels du serviteur.</li>
        </ul>
      </div>
    </div>
    <div class="blk">
      <div class="title">Sortie pour un Tour de Jeu</div>
      <div class="text">
        <p><span class="statement-lineno">Une seule ligne</span> contenant une ou plusieurs commandes séparées par un point-virgule (<const>;</const>), ou <action>WAIT</action> :</p>
        <ul>
          <!-- BEGIN level1 -->
          <li><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var> pour invoquer un serviteur de type <var>TYPE</var> (<const>HOUND</const> ou <const>GUARD</const>) sur votre Pentagramme libre <var>pentagramId</var>.</li>
          <!-- END -->
          <!-- BEGIN level2 level3 -->
          <li><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var> pour invoquer un serviteur de type <var>TYPE</var> (<const>HOUND</const>, <const>GUARD</const> ou <const>WRAITH</const>) sur votre Pentagramme libre <var>pentagramId</var>.</li>
          <!-- END -->
          <li><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> pour déplacer votre serviteur <var>minionId</var> vers (<var>targetX</var>, <var>targetY</var>).</li>
          <li><action>MSG</action> <var>text</var> pour afficher un message optionnel sur votre panneau (jusqu'à <const>28</const> caractères, coût <const>0</const> Gemme).</li>
          <li><action>WAIT</action> pour ne rien faire (ignoré si d'autres commandes sont soumises).</li>
        </ul>
        <p>Vous pouvez envoyer plusieurs commandes au cours du même tour tant que vous disposez d'assez de Gemmes pour couvrir leurs coûts.</p>
        <p><span class="statement-lineno">Exemple :</span> <code>ACTIVATE 0 9 5 ; SUMMON 0 GUARD ; MSG Attaque !</code></p>
      </div>
    </div>
    <div class="blk">
      <div class="title">Contraintes</div>
      <div class="text">
        <var>width</var> &isin; {<const>9</const>, <const>11</const>, <const>13</const>}<br>
        <var>height</var> &isin; {<const>9</const>, <const>11</const>, <const>13</const>}<br>
        <var>pentagramCount</var> = <const>5</const><br>
        Temps de réponse pour le premier tour &le; <const>1000</const> ms<br>
        Temps de réponse par tour &le; <const>50</const> ms<br>
        Nombre maximum de tours : <const>100</const>
      </div>
    </div>
  </div>

  <!-- CRÉDITS & CODE SOURCE -->
  <div class="statement-section statement-examples">
    <h1><span class="icon icon-example">&nbsp;</span><span>Crédits &amp; Code Source</span></h1>
    <div class="statement-examples-text">
      <ul>
        <li><b>Inspiration :</b> <i>Conan: Book of Skelos (Overlord Dashboard)</i> et <i>Wizardry : Le Labyrinthe de Nerdna</i>.</li>
        <li><b>Ressources Graphiques :</b> Tuiles et sprites donjon rétro par <a href="https://kenney.nl" target="_blank" rel="noopener noreferrer">Kenney.nl</a> (CC0 1.0 Public Domain), moteur CodinGame SDK.</li>
        <li><b>Code Source :</b> Code source complet de l'arbitre, du viewer PixiJS Dual-Mode et des bots de référence sur GitHub : <a href="https://github.com/CGphilRG/codingame-overlords-labyrinth" target="_blank" rel="noopener noreferrer">https://github.com/CGphilRG/codingame-overlords-labyrinth</a></li>
      </ul>
    </div>
  </div>
</div>
