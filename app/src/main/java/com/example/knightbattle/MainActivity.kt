package com.example.knightbattle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.delay
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavHostController

class MainActivity : ComponentActivity() {

    lateinit var navController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            navController = rememberNavController()
            SetupNavGraph(navController = navController)

        }
    }
}

/* The game is a pokemon style turn based battle game. You play as a Knight with 4 different abilities who battles an ai opponent.

Each player has the below moves:
1. Attack (can be done each move)
2. Holy Strike (can be done, but on a cooldown)
3. Defend (Puts you in a defensive mode, blocking the next attack. Also on a cooldown)
4. Heal (heals you, but on a cooldown)

Each player has the below stats:
1. Name
2. 100 HP

The game is turn based. The player starts. He can choose one regular move per turn. It can also choose
to go into defensive stance (unknown to the other player).

The computer chooses a move based on a hierarchy of priorities, accounting for what is on cooldown.

The music will be like 'Honorable intentions' in Halo. You feel like you are fighting for your life honorably.


Next:
Next I want to create a start screen. I want the player to be able to enter their name, and then it goes into the main battle screen afterwards.
I dont want the enemy phrase to trigger on the first attack, but rather when the game begins.



 */


val player = PlayerNight("Sir $playerName")
val computer = ComputerKnight("Sir Computer")

// Colors
val attackColor = Color(0xFFDC143C)
val healColor = Color(0xFF228B22)
val holyStrikeColor = Color(0xFFDAA520)
val defendColor = Color(0xFF4169E1)
val lightBlackColor = Color(0xff0E0E0E)

// Gamestate

var gameRoll = Math.random()


class MyViewModel : ViewModel() {

    val query = mutableStateOf("")

    var battleText: String by mutableStateOf("Sir $playerName has entered the battle!")
    var playerHp by mutableIntStateOf(100)
    var computerHp by mutableIntStateOf(100)
    var playerTurn: Boolean = true

    var playerHolyStrikeCoolDownRemaining: Int = 0
    var playerHealCoolDownRemaining: Int = 0

    var computerHolyStrikeCoolDownRemaining: Int = 0
    var computerHealCoolDownRemaining: Int = 0

    var playerDefenseCoolDownRemaining: Int = 0

    var computerDefenseCoolDownRemaining: Int = 0

    var isGameOver: Boolean = false

    var playerWins: Boolean = false
    var computerWins: Boolean = false

    var turnCount: Int = 0

    var computerImage: String = "Default"
    var playerImage: String = "Default"

    val computerVictoryPhrases: List<String> = mutableStateListOf(
        "Thou art pwned, peasant!",
        "I dub thee defeated!",
        "Squire, mop up villain!",
        "Victory: mine, excuses: thine.",
        "Honor restored, ale time!"
    )

    val computerBeginningPhrases: List<String> = mutableStateListOf(
        "Come at me, ye overconfident oaf.",
        "Alas, steel awaits thy folly.",
        "Fie, another Tuesday skirmish.",
        "Ha! Thy challenge? I laugh at it.",
        "Prepare for a thunderous thrashing!",
        "Ho there! Thy doom approaches jauntily.",
        "Draw blades, dullard—adventure beckons!",
        "Onward to oblivion, old chum.",
        "Engage if thou must; I'll oblige.",
        "What ho, harbinger of hubris."
    )


}

open class Knight(val name: String) {
    var defensiveStance = false

    fun attack(opponent: Knight, viewModel: MyViewModel) {

        gameRoll = Math.random()

        if (opponent.defensiveStance) {
            viewModel.battleText = "${opponent.name} blocks the incoming attack!"
            if (viewModel.playerTurn) viewModel.computerImage =
                "defenseHit" else viewModel.playerImage = "defenseHit"

        }


        if (gameRoll > 0.15 && !opponent.defensiveStance) {
            viewModel.battleText = "$name attacks with his sword!"
            if (viewModel.playerTurn) viewModel.computerHp -= 20 else viewModel.playerHp -= 20
            if (viewModel.playerTurn) viewModel.computerImage =
                "attacked" else viewModel.playerImage = "attacked"
        }

        if (gameRoll <= 0.15 && !opponent.defensiveStance) viewModel.battleText =
            "$name tries to attack but misses!"


        opponent.defensiveStance = false

        processTurn(viewModel)
        checkIfGameOver(viewModel)


    }


    fun holyStrike(opponent: Knight, viewModel: MyViewModel) {

        gameRoll = Math.random()

        if (opponent.defensiveStance) {
            viewModel.battleText = "${opponent.name} blocks the incoming Holy Strike!!"
            if (viewModel.playerTurn) viewModel.computerImage =
                "defenseHit" else viewModel.playerImage = "defenseHit"

        }




        if (gameRoll > 0.15 && !opponent.defensiveStance) {
            viewModel.battleText = "$name uses HOLY STRIKE!!"
            if (viewModel.playerTurn) viewModel.computerHp -= 40 else viewModel.playerHp -= 40
            if (viewModel.playerTurn) viewModel.computerImage =
                "holyStriked" else viewModel.playerImage = "holyStriked"
        }
        if (gameRoll <= 0.15 && !opponent.defensiveStance) viewModel.battleText =
            "$name tries to use Holy Strike but misses!"


        if (viewModel.playerTurn) viewModel.playerHolyStrikeCoolDownRemaining = 3
        if (!viewModel.playerTurn) viewModel.computerHolyStrikeCoolDownRemaining = 3

        opponent.defensiveStance = false




        processTurn(viewModel)
        checkIfGameOver(viewModel)


    }

    fun heal(opponent: Knight, viewModel: MyViewModel) {
        viewModel.battleText = "$name recovers 30hp!"
        if (viewModel.playerTurn) viewModel.playerHp += 30
        if (!viewModel.playerTurn) viewModel.computerHp += 30

        if (viewModel.playerHp > 100) viewModel.playerHp = 100
        if (viewModel.computerHp > 100) viewModel.computerHp = 100


        if (viewModel.playerTurn) viewModel.playerHealCoolDownRemaining = 5
        if (!viewModel.playerTurn) viewModel.computerHealCoolDownRemaining = 5

        if (viewModel.playerTurn) viewModel.playerImage = "heal"
        if (!viewModel.playerTurn) viewModel.computerImage = "heal"


        opponent.defensiveStance = false



        processTurn(viewModel)


    }


    fun defend(self: Knight, viewModel: MyViewModel) {
        if (self == player) {
            viewModel.battleText = "$name raises his shield to block the next attack!"
        }
        self.defensiveStance = true
        if (viewModel.playerTurn) viewModel.playerDefenseCoolDownRemaining = 3

        if (!viewModel.playerTurn) viewModel.computerDefenseCoolDownRemaining = 3

        if (viewModel.playerTurn) viewModel.playerImage = "defense"


    }

}

class ComputerKnight(name: String) : Knight(name)

class PlayerNight(name: String) : Knight(name)

fun computerMoves(viewModel: MyViewModel) {
    if (!viewModel.playerTurn && !viewModel.isGameOver) {
        when {
            viewModel.computerHealCoolDownRemaining <= 0 && viewModel.computerHp < 80 -> {
                computer.heal(player, viewModel)
            }

            viewModel.computerHolyStrikeCoolDownRemaining <= 0 -> {
                computer.holyStrike(player, viewModel)
            }

            viewModel.computerDefenseCoolDownRemaining <= 0 -> {
                computer.defend(computer, viewModel); computer.attack(player, viewModel)
            }

            else -> computer.attack(player, viewModel)

        }
    }
}


fun checkIfGameOver(viewModel: MyViewModel) {
    if (viewModel.computerHp <= 0) {
        viewModel.playerWins = true
        viewModel.isGameOver = true
    }

    if (viewModel.playerHp <= 0) {
        viewModel.computerWins = true
        viewModel.isGameOver = true
    }

    if (viewModel.playerWins) {
        viewModel.computerImage = "dead"
        viewModel.battleText = "Sir $playerName has bested Sir Computer!"


    }
    if (viewModel.computerWins) {
        viewModel.playerImage = "dead"
        viewModel.battleText = "Sir Computer has bested Sir $playerName!"
    }


}

fun processTurn(viewModel: MyViewModel) {
    if (viewModel.playerTurn) {
        viewModel.computerHealCoolDownRemaining -= 1; viewModel.computerHolyStrikeCoolDownRemaining -= 1
        viewModel.computerDefenseCoolDownRemaining -= 1;
        when (viewModel.computerImage) {
            "heal" -> viewModel.computerImage = "default"
            "defense" -> viewModel.computerImage = "default"


        }
        when (viewModel.playerImage) {
            "holyStriked" -> viewModel.playerImage = "default"
            "attacked" -> viewModel.playerImage = "default"
            "defenseHit" -> viewModel.playerImage = "default"

        }


    }
    if (!viewModel.playerTurn) {
        viewModel.playerHealCoolDownRemaining -= 1; viewModel.playerHolyStrikeCoolDownRemaining -= 1
        viewModel.playerDefenseCoolDownRemaining -= 1;
        when (viewModel.playerImage) {
            "heal" -> viewModel.playerImage = "default"
            "defense" -> viewModel.playerImage = "default"
            // put defensive scenario in here
        }
        when (viewModel.computerImage) {
            "holyStriked" -> viewModel.computerImage = "default"
            "attacked" -> viewModel.computerImage = "default"
            "defenseHit" -> viewModel.computerImage = "default"
            // put defensive scenario in here
        }


    }


    viewModel.turnCount++

    viewModel.playerTurn = !viewModel.playerTurn
}

fun restartTheGame(viewModel: MyViewModel) {
    viewModel.isGameOver = false
    viewModel.playerWins = false
    viewModel.computerWins = false
    viewModel.turnCount = 0
    viewModel.battleText = ""
    viewModel.playerHp = 100
    viewModel.computerHp = 100
    viewModel.playerTurn = true
    viewModel.playerHolyStrikeCoolDownRemaining = 0
    viewModel.playerHealCoolDownRemaining = 0
    viewModel.computerHolyStrikeCoolDownRemaining = 0
    viewModel.computerHealCoolDownRemaining = 0
    viewModel.playerDefenseCoolDownRemaining = 0
    viewModel.computerDefenseCoolDownRemaining = 0
    viewModel.computerImage = "Default"
    viewModel.playerImage = "Default"


}


@Composable
fun ControlButton(
    clickFunction: () -> Unit,
    text: String,
    color: Color,
    viewModel: MyViewModel,
    cooldown: Int = 0
) {
    Button(
        onClick = clickFunction,
        border = if (player.defensiveStance && text == "Defend") BorderStroke(
            2.dp,
            Color.Gray
        ) else null,
        modifier = Modifier.fillMaxWidth(),
        colors = if (cooldown <= 0) ButtonDefaults.buttonColors(color) else ButtonDefaults.buttonColors(
            Color.Black
        ),
        enabled = (viewModel.playerTurn && !viewModel.isGameOver)

    ) { Text(text = text) }
}


@Composable
fun MainScreen(viewModel: MyViewModel) {
    LaunchedEffect(viewModel.playerTurn) {
        delay(1500L)
        computerMoves(viewModel)
        delay(1500L)

    }



    Column(
        modifier = Modifier
            .background(Color.Black)
            .fillMaxSize()
            .padding(top = 120.dp, bottom = 120.dp)

    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = when {
                    (viewModel.isGameOver && !viewModel.playerWins) -> viewModel.computerVictoryPhrases.random()
                    (viewModel.turnCount == 0 && !player.defensiveStance) -> viewModel.computerBeginningPhrases.random()
                    else -> ""

                },

                style = MaterialTheme.typography.titleLarge, color = Color.White
            )
        }


        Column(
            modifier = Modifier
                .background(Color.White)
                .fillMaxSize()


        ) {


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .background(Color.Black),
                horizontalArrangement = Arrangement.End
            ) {
                Column(
                    modifier = Modifier.fillMaxHeight(),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    repeat(viewModel.computerHp / 10) {
                        Row(
                            modifier = Modifier
                                .background(Color.Green)
                                .height(20.dp)
                                .width(120.dp)
                                .border(0.5.dp, Color.DarkGray)
                        ) {

                        }
                    }


                }


                Image(
                    when (viewModel.computerImage) {
                        "default" -> painterResource(R.drawable.knighttop)
                        "defaultDamaged" -> painterResource(R.drawable.knighttopdamaged)
                        "heal" -> painterResource(R.drawable.knighttopheal)
                        "attacked" -> painterResource(R.drawable.knighttopattacked)
                        "holyStriked" -> painterResource(R.drawable.knighttopholystriked)
                        "defenseHit" -> painterResource(R.drawable.knighttopdefensewhitehit)
                        "dead" -> painterResource(R.drawable.knighttopdead)
                        else -> painterResource(R.drawable.knighttop)
                    },

                    contentDescription = "Knight Battle"
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .background(Color.Black),
                horizontalArrangement = Arrangement.Start
            ) {
                Image(
                    painter =
                        when (viewModel.playerImage) {
                            "default" -> painterResource(R.drawable.knightbottom)
                            "defaultDamaged" -> painterResource(R.drawable.knightbottomdamaged)
                            "heal" -> painterResource(R.drawable.knightbottomheal)
                            "attacked" -> painterResource(R.drawable.knightbottomattacked)
                            "holyStriked" -> painterResource(R.drawable.knightbottomholystriked)
                            "defense" -> painterResource(R.drawable.knightbottomdefensewhite)
                            "defenseHit" -> painterResource(R.drawable.knightbottomdefensewhitehit)
                            "dead" -> painterResource(R.drawable.knightbottomdead)
                            else -> painterResource(R.drawable.knightbottom)

                        }
                    ,

                    contentDescription = "Knight Battle"
                )

                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(start = 5.dp, end = 4.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    repeat(viewModel.playerHp / 10) {
                        Row(
                            modifier = Modifier
                                .background(Color.Green)
                                .height(20.dp)
                                .width(120.dp)
                                .border(0.5.dp, Color.DarkGray)
                        ) {

                        }
                    }


                }


            }


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.5f)
                    .background(Color.Gray)
            ) {

                Column(
                    modifier = Modifier
                        .background(lightBlackColor)
                        .fillMaxWidth(if (viewModel.playerTurn) 0.3f else 0f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center

                ) {

                    if (viewModel.playerTurn && !viewModel.isGameOver) {
                        ControlButton(
                            { player.attack(computer, viewModel) },
                            "Attack",
                            attackColor,
                            viewModel
                        )
                        ControlButton(
                            {
                                if (viewModel.playerHolyStrikeCoolDownRemaining <= 0) player.holyStrike(
                                    computer,
                                    viewModel
                                ) else null
                            },
                            if (viewModel.playerHolyStrikeCoolDownRemaining <= 0) "Holy Strike" else "",
                            holyStrikeColor,
                            viewModel,
                            viewModel.playerHolyStrikeCoolDownRemaining
                        )
                        ControlButton(
                            {
                                if (viewModel.playerHealCoolDownRemaining <= 0) player.heal(
                                    computer,
                                    viewModel
                                ) else null
                            },
                            if (viewModel.playerHealCoolDownRemaining <= 0) "Heal" else "",
                            healColor,
                            viewModel,
                            viewModel.playerHealCoolDownRemaining
                        )
                        ControlButton(
                            {
                                if (viewModel.playerDefenseCoolDownRemaining <= 0) player.defend(
                                    player,
                                    viewModel
                                ) else null
                            },
                            if (viewModel.playerDefenseCoolDownRemaining <= 0) "Defend" else "",
                            defendColor,
                            viewModel,
                            viewModel.playerDefenseCoolDownRemaining
                        )
                    }


                }



                Column(
                    modifier = Modifier
                        .background(lightBlackColor)
                        .fillMaxWidth(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally

                ) {
                    Text(
                        modifier = Modifier.animateContentSize(),
                        text = viewModel.battleText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    if (viewModel.isGameOver)
                        Button(
                            onClick = { restartTheGame(viewModel) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                            colors = ButtonDefaults.buttonColors(Color.DarkGray)
                        ) {
                            Text(text = "Restart")
                        }

                }


            }

        }

    }
}


@Preview(showBackground = true)
@Composable
fun BattlePreview() {
    val previewViewModel = remember { MyViewModel() }
    MainScreen(previewViewModel)


}