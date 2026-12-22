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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import kotlinx.coroutines.launch
import kotlin.collections.get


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
            StartScreen(navigationController, userManager)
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
        composable(route = "win_screen"){
            WinScreen(navigationController, userManager)
        }
        composable(route = "lose_screen"){
            LoseScreen(navigationController)
        }
    }
}

@Composable
fun StartScreen(navController: NavController, userManager: UserManager){
    var loggedIn by rememberSaveable {mutableStateOf(false)}
    val userList by userManager.users.collectAsState()
    Surface(
        color = Color.DarkGray,
        modifier = Modifier
            .fillMaxSize()
    ){
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ){
            Image(
                painter = painterResource(R.drawable.american_woodcock__95252_),
                contentDescription = "woodcock"
            )
            Spacer(modifier = Modifier.height(60.dp))
            Text(
                text = "(American)",
                fontSize = 12.sp,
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
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                onClick = {if (!loggedIn){
                    loggedIn = true
                    navController.navigate("users_screen")
                } else {
                    loggedIn = false
                }}
            ) {
                Text(text = "log in", fontSize = 40.sp)
            }
        }
    }
}

@Composable
fun LoginScreen(navController: NavController, userManager: UserManager){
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
                    painter = painterResource(R.drawable.baseline_add_24),
                    contentDescription = "Floating action button"
                )
            }
        }
    ) { innerPadding ->  // you might see an error here, but it's
        // actually a warning and you can ignore
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color.LightGray)
                .fillMaxSize()
        ){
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
            if (makingUser){
                TextField(
                    value = textFieldValue,
                    singleLine = true,
                    keyboardActions = KeyboardActions(
                        onDone = {
                            val name: String = textFieldValue
                            if (name != ""){
                                userManager.addUser(name)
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
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun ExpoScreen(navController: NavController, userManager: UserManager, index: Int){
    var confirmedUser by rememberSaveable { mutableStateOf(false) }
    val userList by userManager.users.collectAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color.LightGray)
            .fillMaxSize()
    ){
        if (!confirmedUser){
            Spacer(modifier = Modifier.height(60.dp))
            Text(
                text = "Are you sure you'd like to continue as ${userList[index].username}?",
                fontSize = 32.sp
            )
            Button(
                onClick = {
                    confirmedUser = true
                }
            ) {
                Text(text = "Yes, I'm sure", fontSize = 16.sp)
            }
            Button(
                onClick = {
                    navController.popBackStack()
                }
            ) {
                Text(text = "No", fontSize = 16.sp)
            }
        } else {
            Surface(
                color = Color.Black,
                modifier = Modifier
                    .fillMaxSize()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ){

                    //show some lore, basic stuff

                    //also tell player how to play game and what they need to do
                    Text("You, a lone, stalwart (american) Woodcock have journeyed far into the decrepit, apocalyptic land of arkanas.", color = Color.Yellow)
                    Spacer(modifier = Modifier.height(10.dp))
                    Image(
                        painter = painterResource(R.drawable.images),
                        contentDescription = "arkansas"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "clearly god is not here\nBut you will succeed where others have failed and bring this state back to redemption\nWhen beginning your mission, you will see 2 boxes: box 1 'shake your head', when clicked, will add 1 to your total score. box 2: 'shake your head (YOU SEE THEM)', when clicked, will add one to your score and has a 50/50 chance of adding or subtracting 1 from your remaining time. Your goal is to click 13 times as fast as possible in your alloted time. your time will begin the moment you see that a predator has spotted you. Good luck and godspeed!", color = Color.Yellow)
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {

                        }
                    ) {
                        Text("begin mission", fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GameScreen(navController: NavController, userManager: UserManager, index: Int){
    Column(){
        //show wood pussy approaching slowly (find out a way to scale up images,
        //and scale it up a small bit every second maybe?

        //timer left to scare it away should be in the top left
        //either beneath it or top right of screen should be how many clicks left

        //should bring you to win screen if you get enough clicks in time
        //should bring you to lose screen if you didn't
    }
}

@Composable
fun LoseScreen(navController: NavController){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ){
        //should show you lost text, and display amount of clicks left

        //should have button to bring you back to the game screen
        Surface(
            color = Color.Black,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                Image(
                    painter = painterResource(R.drawable.pngtree_hell_death_horror_cartoon_black_png_image_3984030),
                    contentDescription = "death"
                )
                Spacer(modifier = Modifier.height(50.dp))
                Text(text = "You have failed", color = Color.Red, fontSize = 40.sp)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                    navController.popBackStack()
                    }
                ) {
                    Text(text = "play again", fontSize = 25.sp)
                }
            }
        }
    }
}
@Composable
fun WinScreen(navController: NavController, userManager: UserManager){
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(Color.Yellow)
    ){
        //should have congratulations text and time you beat it in
        //maybe add images

        //should update fastest time for the user via DataManager class
        //if first time beating it, should update that via DataManager class

        //should have button to bring you back to start screen
        Spacer(modifier = Modifier.height(40.dp))
        Text(text = "CONGARTS YUO WIIIIN!\nScore: ", fontSize = 60.sp, color = Color.Green)
        Spacer(modifier = Modifier.height(20.dp))
        Text(text = "u da best, around", fontSize = 15.sp, color = Color.Green)

        Button(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("play again")
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                navController.navigate("start_screen")
            }
        ) {
            Text("back to start page")
        }
    }
}

@Composable
fun UserRow(user: User, rowClicked: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(180,240,160),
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
            verticalAlignment = Alignment.CenterVertically
        ){
            Column {
                Text(
                    text = "Username: ${user.username}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )
                Text(
                    text = "Best Time: ${if (user.bestTime == -1.0) "N/A" else user.bestTime}",
                    fontSize = 28.sp,
                    modifier = Modifier.padding(start = 8.dp, bottom = 8.dp, end = 8.dp)
                )
                Text(
                    text = "Completed: ${user.completed}",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}