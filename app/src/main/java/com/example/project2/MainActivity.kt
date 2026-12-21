package com.example.project2

import android.os.Bundle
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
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
        composable(route = "start_screen"){
            StartScreen(navigationController)
        }
        composable(route = "login_screen"){
            LoginScreen(navigationController, userManager)
        }
        composable(route = "expo_screen"){
            ExpoScreen()
        }
        composable(route = "game_screen"){
            GameScreen()
        }
        composable(route = "win_screen"){
            WinScreen()
        }
        composable(route = "lose_screen"){
            LoseScreen()
        }
    }
}

@Composable
fun StartScreen(navController: NavController){
    val context = LocalContext.current
    val dataManager = DataManager(context)
    val loggedIn by dataManager.isLoggedInFlow.collectAsState(initial = false)
    Surface(
        color = Color.DarkGray,
        modifier = Modifier
            .fillMaxSize()
    ){
        //maybe put in a box to render an image beneath the text?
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
                onClick = {if (loggedIn){
                    navController.navigate("login_screen")
                } else {

                }}
            ) {
                Text(if (loggedIn) "log out" else "log in", fontSize = 40.sp)
            }
            //if else statement here, either showing a button if logged in,
            //otherwise, show text saying "log in"

            //if logged in, show list of other user's and their times,
            //otherwise, button to log in, will need to ask for username somehow, and verify if account exists
            //if account exists, use that one's stuff, otherwise add new one to DataManager class
        }
    }
}

@Composable
fun LoginScreen(navController: NavController, userManager: UserManager){
    val userList by userManager.users.collectAsState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(Color.LightGray)
            .fillMaxSize()
    ){
        LazyColumn(
            contentPadding = PaddingValues(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(userList.size) { rowIdx ->
                UserRow(user = userList[rowIdx]) {
                    navController.popBackStack()
                }
            }
        }
    }
}

@Composable
fun ExpoScreen(){
    Column(){
        //show some lore, basic stuff

        //also tell player how to play game and what they need to do
    }
}

@Composable
fun GameScreen(){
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
fun WinScreen(){
    Column(){
        //should have congratulations text and time you beat it in
        //maybe add images

        //should update fastest time for the user via DataManager class
        //if first time beating it, should update that via DataManager class

        //should have button to bring you back to start screen
    }
}

@Composable
fun LoseScreen(){
    Column(){
        //should show you lost text, and display amount of clicks left

        //should have button to bring you back to the game screen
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
                    text = "Completed: ${user.bestTime}",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1.0f))  // consumes all available width after the other two elements (without weight) are sized, thus pushing the column left and the star right

        }
    }
}