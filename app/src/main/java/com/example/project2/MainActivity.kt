package com.example.project2

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.dataStore
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project2.ui.theme.Project2Theme
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.collections.get
import kotlin.random.Random
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.style.TextAlign


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainLayout()
        }
    }
}

@Composable
fun MainLayout(){
    val userManager: UserManager = viewModel(factory = UserManager.factory)
    val navigationController = rememberNavController()
    NavHost(navController = navigationController, startDestination = "start_screen"){
        composable(route = "start_screen") {
            StartScreen(navigationController)
        }
        composable(route = "users_screen"){
            LoginScreen(navigationController, userManager)
        }
        composable(
            route = "expo_screen/{index}",
            arguments = listOf(navArgument("index"){
                type = NavType.IntType
            })
        ) {previousScreen ->
            val index = previousScreen.arguments?.getInt("index") ?: 0
            ExpoScreen(navigationController, userManager, index)
        }
        composable(
            route = "game_screen/{index}",
            arguments = listOf(navArgument("index"){
                type = NavType.IntType
            })
        ) {previousScreen ->
            val index = previousScreen.arguments?.getInt("index") ?: 0
            GameScreen(navigationController, userManager, index)
        }
        composable(
            route = "win_screen/{timeLeft}",
            arguments = listOf(navArgument("timeLeft"){
                type = NavType.FloatType
            })
        ){previousScreen ->
            val time = previousScreen.arguments?.getFloat("timeLeft") ?: 0.0f
            WinScreen(navigationController, time)
        }
        composable(
            route = "lose_screen/{index}",
            arguments = listOf(navArgument("index"){
                type = NavType.IntType
            })
        ) {previousScreen ->
            val index = previousScreen.arguments?.getInt("index") ?: 0
            LoseScreen(navigationController, index)
        }
    }
}

@Composable
fun StartScreen(navController: NavController) {
    Log.i("StartScreen", "start screen launched")
    var loggedIn by rememberSaveable { mutableStateOf(false) }

    Surface(
        color = Color.DarkGray,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = Color.Black,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(bottom = 24.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.american_woodcock__95252_),
                        contentDescription = "woodcock",
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Text(
                    text = "(American)",
                    fontSize = 14.sp,
                    color = Color.Yellow
                )
                Text(
                    text = "Woodcock",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Yellow
                )
                Text(
                    text = "Crusaders",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Yellow
                )
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                onClick = {
                    if (!loggedIn) {
                        loggedIn = true
                        navController.navigate("users_screen")
                    } else {
                        loggedIn = false
                    }
                }
            ) {
                Text(text = "log in", fontSize = 40.sp)
            }
        }
    }
}


@Composable
fun LoginScreen(navController: NavController, userManager: UserManager) {
    val userList by userManager.users.collectAsState()
    var makingUser by rememberSaveable { mutableStateOf(false) }
    var textFieldValue by rememberSaveable { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    makingUser = true
                },
            ) {
                Icon(
                    painter = painterResource(R.drawable.outline_album_24),
                    contentDescription = "Floating action button"
                )
            }
        }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color.LightGray)
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
        ) {
            LazyColumn(
                contentPadding = PaddingValues(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .weight(1.0f)
                    .statusBarsPadding()
            ) {
                items(userList.size) { rowIdx ->
                    UserRow(user = userList[rowIdx]) {
                        navController.navigate("expo_screen/$rowIdx")
                    }
                }
            }

            if (makingUser) {
                Surface(
                    color = Color.DarkGray,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        TextField(
                            value = textFieldValue,
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(

                                onDone = {
                                    val name: String = textFieldValue
                                    if (name != "") {
                                        userManager.addUser(name)
                                        textFieldValue = ""
                                    }
                                    makingUser = false
                                }
                            ),
                            onValueChange = {
                                textFieldValue = it
                            },
                            label = {
                                Text(
                                    text = "Username:",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Button(
                            onClick = {
                                val name: String = textFieldValue
                                if (name != "") {
                                    userManager.addUser(name)
                                    textFieldValue = ""
                                }
                                makingUser = false
                            }
                        ) {
                            Text("Add")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpoScreen(navController: NavController, userManager: UserManager, index: Int) {
    var confirmedUser by rememberSaveable { mutableStateOf(false) }
    val userList by userManager.users.collectAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color.LightGray)
            .fillMaxSize()
    ) {
        if (!confirmedUser) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Are you sure you'd like to continue as ${userList[index].username}?",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    navController.popBackStack()
                                }
                            ) {
                                Text(text = "No", fontSize = 16.sp)
                            }
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    confirmedUser = true
                                }
                            ) {
                                Text(text = "Yes, I'm sure", fontSize = 16.sp)
                            }
                        }
                    }
                }
            }
        } else {
            Surface(
                color = Color.Black,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        color = Color.DarkGray,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "You, a lone, stalwart (american) Woodcock have journeyed far into the decrepit, apocalyptic land of arkansas.",
                                color = Color.Yellow,
                                textAlign = TextAlign.Center,
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Image(
                                painter = painterResource(R.drawable.images),
                                contentDescription = "arkansas"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "clearly god is not here\n" +
                                        "But you will succeed where others have failed and bring this state back to redemption\n" +
                                        "When beginning your mission, you will see 2 boxes: box 1 'shake your head', when clicked, will add 1 to your total score. " +
                                        "box 2: 'shake your head (YOU SEE THEM)', when clicked, will add one to your score and has a 50/50 chance of adding or subtracting 1 from your remaining time. " +
                                        "Your goal is to click 100 times in 30 seconds. your time will begin the moment begin your mission. " +
                                        "Good luck and godspeed!",
                                color = Color.Yellow,
                                fontSize = 18.sp
                            )
                        }
                    }

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        onClick = {
                            navController.navigate("game_screen/$index")
                        }
                    ) {
                        Text("begin mission", fontSize = 18.sp)
                    }
                }
            }
        }
    }
}


@Composable
fun GameScreen(navController: NavController, userManager: UserManager, index: Int) {
    val userList by userManager.users.collectAsState()
    var timeLeft by rememberSaveable { mutableFloatStateOf(30.0f) }
    var clicksLeft by rememberSaveable { mutableIntStateOf(100) }
    var playing by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(key1 = playing) {
        while (playing) {
            delay(100L)
            timeLeft -= 0.1f
            if (timeLeft <= 0) {
                playing = false
                navController.navigate("lose_screen/$index")
            }
        }
    }

    Surface(
        color = Color.DarkGray,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = Color.Black,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Time left: ${String.format("%.1f", timeLeft)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Yellow
                        )
                    }
                }

                Surface(
                    color = Color.Black,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Clicks left: $clicksLeft",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp)
            ) {
                //insert image here, I'll leave it to you Ori
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        clicksLeft--
                        if (clicksLeft <= 0 && playing) {
                            playing = false
                            if (userList[index].bestTime <= timeLeft) {
                                userManager.updateUserAtIndex(
                                    index = index,
                                    updatedUsername = userList[index].username,
                                    updatedBestTime = timeLeft,
                                    updatedCompleted = true
                                )
                            }
                            navController.navigate("win_screen/$timeLeft")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text(text = "Shake Your Head", fontSize = 18.sp)
                }

                Button(
                    onClick = {
                        clicksLeft--
                        if (clicksLeft <= 0 && playing) {
                            playing = false
                            if (userList[index].bestTime <= timeLeft) {
                                userManager.updateUserAtIndex(
                                    index = index,
                                    updatedUsername = userList[index].username,
                                    updatedBestTime = timeLeft,
                                    updatedCompleted = true
                                )
                            }
                            navController.navigate("win_screen/$timeLeft")
                        } else {
                            val num = Random.nextInt(2)
                            if (num == 1) {
                                timeLeft++
                            } else {
                                timeLeft--
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                ) {
                    Text(
                        text = "Shake Your Head\n(YOU SEE THEM)",
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
@Composable
fun LoseScreen(navController: NavController, index: Int) {
    Surface(
        color = Color.Black,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = painterResource(R.drawable.pngtree_hell_death_horror_cartoon_black_png_image_3984030),
                    contentDescription = "death"
                )
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "You have failed",
                    color = Color.Red,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                onClick = {
                    navController.navigate("game_screen/$index")
                }
            ) {
                Text(text = "play again", fontSize = 25.sp)
            }
        }
    }
}

@Composable
fun WinScreen(navController: NavController, timeLeft: Float) {
    Surface(
        color = Color.Yellow,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                color = Color.DarkGray,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "CONGARTS YUO WIIIIN! \nTime left: $timeLeft",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = Color.Green
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "u da best, around",
                        fontSize = 18.sp,
                        color = Color.Green
                    )
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                onClick = {
                    navController.navigate("users_screen")
                }
            ) {
                Text("back to users page", fontSize = 18.sp)
            }
        }
    }
}


@Composable
fun UserRow(user: User, rowClicked: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(180, 240, 160),
            contentColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = rowClicked
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Username: ${user.username}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Completed: ${user.completed}",
                    fontSize = 14.sp
                )
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Best Time:\n${if (user.bestTime == -1.0f) "N/A" else user.bestTime}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}