<!-- LEAGUES level1 level2 level3 -->
<div id="statement_back" class="statement_back" style="display:none"></div>
<div class="statement-body">
  <!-- LEAGUE ALERT -->
  <div style="color: #7cc576; background-color: rgba(124, 197, 118,.1); padding: 20px; margin-bottom: 15px; text-align: left">
    <!-- BEGIN level1 -->
    <p style="margin-bottom: 0"><b>Wood 3 League:</b> Spend your Energy Gems to summon <b>HOUND</b> and <b>GUARD</b> minions on controlled Pentagrams and activate each minion once per turn. Advanced minion classes and Frenzy double-activations unlock in higher leagues.</p>
    <!-- END -->
    <!-- BEGIN level2 -->
    <p style="margin-bottom: 0"><b>Wood 2 League:</b> Ranged spectral <b>WRAITH</b> minions (<const>16</const> HP, <const>7</const> ATK, range <const>2</const>) are now unlocked for summoning!</p>
    <!-- END -->
    <!-- BEGIN level3 -->
    <p style="margin-bottom: 0"><b>Wood 1 League:</b> <b>Frenzy Double-Activation</b> is now unlocked! You may activate the same minion up to <b>2 times per turn</b> (cost <const>1</const> Gem for the first activation, <const>2</const> Gems for the second).</p>
    <!-- END -->
  </div>

  <!-- GOAL -->
  <div class="statement-section statement-goal">
    <h1><span class="icon icon-goal">&nbsp;</span><span>The Goal</span></h1>
    <div class="statement-goal-content">
      Asymmetric tactical board-game duel inspired by <i>Conan: Book of Skelos (Overlord Dashboard)</i> and <i>Nerdna's Labyrinth</i>. Allocate your <b>Energy Gems</b> each turn between summoning undead legions on <b>Pentagrams</b> and activating minions to destroy the rival Overlord's <b>Sanctum</b>!
    </div>
  </div>

  <!-- RULES -->
  <div class="statement-section statement-rules">
    <h1><span class="icon icon-rules">&nbsp;</span><span>Rules</span></h1>
    <div class="statement-rules-content">
      <p>The battle unfolds on a rotational symmetric <const>11</const>&times;<const>11</const> thin-wall labyrinth where every tile is walkable (including both Sanctums) and bounded by outer walls on all four sides. Cell edges may carry directional <b>thin walls</b> (encoded per cell as an uppercase hexadecimal bitmask <const>0</const>&ndash;<const>F</const>: <const>1</const>=North, <const>2</const>=East, <const>4</const>=South, <const>8</const>=West) that block <b>movement only</b> (combat range uses Manhattan distance and ignores thin walls). Coordinate <var>x</var> increases to the right and <var>y</var> increases downwards, with <const>(0, 0)</const> at the top-left corner. Two Overlord Sanctums (<const>40</const> Hit Points (HP) each, at <const>(1, 5)</const> and <const>(9, 5)</const>) and <const>5</const> Summoning Pentagrams anchor the arena.</p>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">Energy Gems &amp; Minion Legions</h3>
      <p>At the start of each turn, each Overlord receives fresh <b>Energy Gems</b> equal to <const>9</const> &minus; <var>leagueLevel</var> + number of Pentagrams they control. Unspent Gems do not carry over turns. Commands on a turn's output line are processed sequentially from left to right (and Player <const>0</const> before Player <const>1</const>). You may issue multiple <action>SUMMON</action> and <action>ACTIVATE</action> commands in the same turn while you have Gems. Here, <b>ATK</b> is the damage dealt per attack against an enemy minion or the enemy Sanctum:</p>
      <ul>
        <li><b><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var>:</b> Summons a new minion onto an unoccupied Pentagram that you control:
          <ul>
            <li><b><const>HOUND</const></b> (Cost <const>2</const> Gems, <const>12</const> HP, <const>6</const> ATK, Speed <const>2</const>, Range <const>1</const>): Fast hunter.</li>
            <li><b><const>GUARD</const></b> (Cost <const>3</const> Gems, <const>24</const> HP, <const>8</const> ATK, Speed <const>1</const>, Range <const>1</const>): Heavy armored skeleton.</li>
            <!-- BEGIN level2 -->
            <li class="statement-new-league-rule"><b><const>WRAITH</const></b> (Cost <const>4</const> Gems, <const>16</const> HP, <const>7</const> ATK, Speed <const>1</const>, Range <const>2</const>): Ranged spectral caster.</li>
            <!-- END -->
            <!-- BEGIN level3 -->
            <li><b><const>WRAITH</const></b> (Cost <const>4</const> Gems, <const>16</const> HP, <const>7</const> ATK, Speed <const>1</const>, Range <const>2</const>): Ranged spectral caster.</li>
            <!-- END -->
          </ul>
        </li>
        <!-- BEGIN level1 -->
        <li><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Cost <const>1</const> Gem, max <const>1</const> activation/turn per minion):</b> Moves any owned minion (<const>HOUND</const> or <const>GUARD</const>) up to its <b>Speed</b> orthogonal steps along a shortest unblocked-wall path toward (<var>targetX</var>, <var>targetY</var>). At most one minion may occupy a tile and minions cannot move through other minions (blocked steps stay in place).</li>
        <!-- END -->
        <!-- BEGIN level2 -->
        <li><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Cost <const>1</const> Gem, max <const>1</const> activation/turn per minion):</b> Moves any owned minion (<const>HOUND</const>, <const>GUARD</const>, or <const>WRAITH</const>) up to its <b>Speed</b> orthogonal steps along a shortest unblocked-wall path toward (<var>targetX</var>, <var>targetY</var>). At most one minion may occupy a tile and minions cannot move through other minions (blocked steps stay in place).</li>
        <!-- END -->
        <!-- BEGIN level3 -->
        <li class="statement-new-league-rule"><b><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> (Frenzy: up to <const>2</const> activations/turn per minion &mdash; cost <const>1</const> Gem for 1st, <const>2</const> Gems for 2nd):</b> Moves any owned minion (<const>HOUND</const>, <const>GUARD</const>, or <const>WRAITH</const>) up to its <b>Speed</b> orthogonal steps along a shortest unblocked-wall path toward (<var>targetX</var>, <var>targetY</var>). At most one minion may occupy a tile and minions cannot move through other minions (blocked steps stay in place).</li>
        <!-- END -->
      </ul>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">End-of-Turn Combat &amp; Scoring</h3>
      <ol>
        <li><b>Pentagram Capture:</b> After all <action>SUMMON</action> and <action>ACTIVATE</action> commands resolve, any Pentagram occupied by a living minion (one that ends movement on it; merely passing through does not capture it) becomes controlled by that minion's owner, overriding neutral or enemy control (including enemy Sanctum Pentagrams). Ownership persists after the minion moves away or dies.</li>
        <!-- BEGIN level1 -->
        <li><b>Simultaneous Attacks:</b> Every living minion (including unactivated minions and minions summoned this turn) automatically makes one attack <b>simultaneously</b> (using pre-combat HP before any removals, so kill order never prevents a minion from attacking). Minions do not require an <action>ACTIVATE</action> command to attack:
          <ul>
            <li>If the enemy Sanctum is within Manhattan distance &le; <b>Range</b> (<const>1</const>, including <const>0</const> when standing on it), the minion strikes the enemy Sanctum for <b>ATK</b> damage and awards <b>+<const>2 &times; ATK</const> points</b>.</li>
            <li>Otherwise, it attacks the weakest enemy minion (lowest current HP; ties broken by lowest <var>minionId</var>) within Manhattan distance &le; <b>Range</b> (<const>1</const>) for <b>ATK</b> damage.</li>
          </ul>
        </li>
        <!-- END -->
        <!-- BEGIN level2 level3 -->
        <li><b>Simultaneous Attacks:</b> Every living minion (including unactivated minions and minions summoned this turn) automatically makes one attack <b>simultaneously</b> (using pre-combat HP before any removals, so kill order never prevents a minion from attacking). Minions do not require an <action>ACTIVATE</action> command to attack:
          <ul>
            <li>If the enemy Sanctum is within Manhattan distance &le; <b>Range</b> (<const>1</const> for <const>HOUND</const>/<const>GUARD</const>, <const>2</const> for <const>WRAITH</const>; including <const>0</const> when standing on it and ignoring thin walls), the minion strikes the enemy Sanctum for <b>ATK</b> damage and awards <b>+<const>2 &times; ATK</const> points</b>.</li>
            <li>Otherwise, it attacks the weakest enemy minion (lowest current HP; ties broken by lowest <var>minionId</var>) within Manhattan distance &le; <b>Range</b> for <b>ATK</b> damage.</li>
          </ul>
        </li>
        <!-- END -->
        <li><b>Removals:</b> After all attacks resolve, every minion with HP &le; <const>0</const> is removed and awards <b>+<const>5</const> points</b> to the opposing Overlord.</li>
        <li><b>Pentagram Control Points:</b> Each player gains <b>+<const>2</const> points</b> per Pentagram they control.</li>
        <li><b>Sanctum Check:</b> Both Sanctums are checked only after the entire turn resolves. If only one Sanctum reaches <const>0</const> HP, the surviving Overlord gains a <b>+<const>50</const> point</b> bonus and wins immediately. If both Sanctums reach <const>0</const> HP on the same turn, the game ends immediately without the victory bonus, and the player with the higher score wins (or draw if tied).</li>
      </ol>

      <h3 style="font-size: 16px; font-weight: 700; padding-top: 10px">Invalid &amp; Unexecutable Commands</h3>
      <ul>
        <li><b>Invalid commands</b> are commands that do not follow the required syntax (empty output, empty segment around <const>;</const>, unknown action name, wrong argument count, non-integer IDs/coordinates, or unknown minion <var>TYPE</var>). Sending an invalid command immediately disqualifies your Overlord (<const>-1</const> score) and ends the game.</li>
        <li><b>Unexecutable commands</b> are syntactically valid commands whose conditions are not met at runtime (insufficient Gems, <const>WRAITH</const> in Wood 3, unknown or unowned/occupied <var>pentagramId</var>, unknown or enemy <var>minionId</var>, activation limit already reached, or out-of-bounds target coordinates). They are silently ignored without penalty while subsequent commands on the line continue to execute.</li>
      </ul>

      <div class="statement-victory-conditions">
        <div class="icon victory"></div>
        <div class="blk">
          <div class="title">Victory Conditions</div>
          <div class="text"><ul style="padding-bottom:0"><li>Destroy the rival Overlord's Sanctum while yours survives, or have a higher score after <const>100</const> turns (or if both Sanctums fall simultaneously).</li></ul></div>
        </div>
      </div>
      <div class="statement-lose-conditions">
        <div class="icon lose"></div>
        <div class="blk">
          <div class="title">Defeat Conditions</div>
          <div class="text"><ul style="padding-bottom:0"><li>Your Sanctum is destroyed while your opponent's survives, or you have a lower score after <const>100</const> turns.</li><li>Your program times out or outputs an invalid command.</li></ul></div>
        </div>
      </div>
    </div>
  </div>

  <!-- PROTOCOL -->
  <div class="statement-section statement-protocol">
    <h1><span class="icon icon-protocol">&nbsp;</span><span>Game Protocol</span></h1>
    <div class="blk">
      <div class="title">Initialization Input</div>
      <div class="text">
        <p><span class="statement-lineno">Line 1:</span> 3 space-separated integers <var>width</var>, <var>height</var> and <var>leagueLevel</var>, the dimensions of the labyrinth (<const>11</const>&times;<const>11</const>) and the current league level (<const>3</const>=Wood 3, <const>2</const>=Wood 2, <const>1</const>=Wood 1).</p>
        <p><span class="statement-lineno">Line 2:</span> 4 space-separated integers <var>mySanctumX</var>, <var>mySanctumY</var>, <var>oppSanctumX</var> and <var>oppSanctumY</var>, the coordinates of your Overlord Sanctum and your opponent's Sanctum.</p>
        <p><span class="statement-lineno">Next <var>height</var> lines:</span> a string <var>row</var> of length <var>width</var> of uppercase hexadecimal digits (<const>0</const>&ndash;<const>F</const>), where each digit encodes the static directional <b>thin walls</b> on that cell's edges (<const>1</const>=North, <const>2</const>=East, <const>4</const>=South, <const>8</const>=West).</p>
      </div>
    </div>
    <div class="blk">
      <div class="title">Input for One Game Turn</div>
      <div class="text">
        <p><span class="statement-lineno">Line 1:</span> 3 space-separated integers <var>gems</var>, <var>mySanctumHp</var> and <var>oppSanctumHp</var>, your available Energy Gems for this turn and the remaining HP of both Sanctums.</p>
        <p><span class="statement-lineno">Next line:</span> an integer <var>pentagramCount</var>, the number of Summoning Pentagrams (<const>5</const>).</p>
        <p><span class="statement-lineno">Next <var>pentagramCount</var> lines:</span> 4 space-separated integers <var>pentagramId</var>, <var>px</var>, <var>py</var> and <var>owner</var>:</p>
        <ul>
          <li><var>pentagramId</var>: unique integer ID of the Pentagram.</li>
          <li><var>px</var>, <var>py</var>: integer coordinates of the Pentagram.</li>
          <li><var>owner</var>: <const>-1</const> = neutral, <const>0</const> = controlled by you, <const>1</const> = controlled by opponent.</li>
        </ul>
        <p><span class="statement-lineno">Next line:</span> an integer <var>minionCount</var>, the total number of living minions.</p>
        <p><span class="statement-lineno">Next <var>minionCount</var> lines:</span> 6 space-separated values <var>minionId</var>, <var>minionOwner</var>, <var>type</var>, <var>x</var>, <var>y</var> and <var>hp</var>:</p>
        <ul>
          <li><var>minionId</var>: unique integer ID of the minion.</li>
          <li><var>minionOwner</var>: <const>0</const> if owned by you (listed first), <const>1</const> if owned by your opponent.</li>
          <!-- BEGIN level1 -->
          <li><var>type</var>: minion class string (<const>HOUND</const> or <const>GUARD</const>).</li>
          <!-- END -->
          <!-- BEGIN level2 level3 -->
          <li><var>type</var>: minion class string (<const>HOUND</const>, <const>GUARD</const> or <const>WRAITH</const>).</li>
          <!-- END -->
          <li><var>x</var>, <var>y</var>: integer coordinates of the minion.</li>
          <li><var>hp</var>: current integer HP of the minion.</li>
        </ul>
      </div>
    </div>
    <div class="blk">
      <div class="title">Output for One Game Turn</div>
      <div class="text">
        <p><span class="statement-lineno">A single line</span> containing one or more semicolon-separated (<const>;</const>) commands, or <action>WAIT</action>:</p>
        <ul>
          <!-- BEGIN level1 -->
          <li><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var> to summon a minion of type <var>TYPE</var> (<const>HOUND</const> or <const>GUARD</const>) onto your unoccupied controlled Pentagram <var>pentagramId</var> (attempting to summon multiple minions onto the same Pentagram in one turn summons only the first and ignores the rest).</li>
          <!-- END -->
          <!-- BEGIN level2 level3 -->
          <li><action>SUMMON</action> <var>pentagramId</var> <var>TYPE</var> to summon a minion of type <var>TYPE</var> (<const>HOUND</const>, <const>GUARD</const> or <const>WRAITH</const>) onto your unoccupied controlled Pentagram <var>pentagramId</var> (attempting to summon multiple minions onto the same Pentagram in one turn summons only the first and ignores the rest).</li>
          <!-- END -->
          <li><action>ACTIVATE</action> <var>minionId</var> <var>targetX</var> <var>targetY</var> to move your minion <var>minionId</var> toward (<var>targetX</var>, <var>targetY</var>).</li>
          <li><action>WAIT</action> to end your turn without spending Gems.</li>
        </ul>
        <p>You may issue multiple <action>SUMMON</action> and <action>ACTIVATE</action> commands in the same turn while you have Gems.<br>Example: <action>ACTIVATE</action> <var>0</var> <var>9</var> <var>5</var> ; <action>SUMMON</action> <var>0</var> <var>GUARD</var></p>
      </div>
    </div>
    <div class="blk">
      <div class="title">Constraints</div>
      <div class="text">
        <var>width</var> = <const>11</const>, <var>height</var> = <const>11</const><br>
        <var>pentagramCount</var> = <const>5</const><br>
        Response time for the first turn &le; <const>1000</const> ms<br>
        Response time per turn &le; <const>50</const> ms<br>
        Maximum number of turns: <const>100</const>
      </div>
    </div>
  </div>

  <!-- CREDITS & SOURCE CODE -->
  <div class="statement-section statement-examples">
    <h1><span class="icon icon-example">&nbsp;</span><span>Credits &amp; Source Code</span></h1>
    <div class="statement-examples-text">
      <ul>
        <li><b>Design Inspiration:</b> <i>Conan: Book of Skelos (Overlord Dashboard)</i> and <i>Wizardry: Nerdna's Labyrinth</i>.</li>
        <li><b>Art Assets:</b> Retro RPG dungeon tiles &amp; creature sprites by <a href="https://kenney.nl" target="_blank" rel="noopener noreferrer">Kenney.nl</a> (CC0 1.0 Public Domain), built with the CodinGame SDK.</li>
        <li><b>Source Code:</b> Complete source code of the referee, Dual-Mode PixiJS viewer, and reference bots on GitHub: <a href="https://github.com/CGphilRG/codingame-overlords-labyrinth" target="_blank" rel="noopener noreferrer">https://github.com/CGphilRG/codingame-overlords-labyrinth</a></li>
      </ul>
    </div>
  </div>
</div>
