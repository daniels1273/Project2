package com.example.project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.project2.ui.theme.Project2Theme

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
    val navigationController = rememberNavController()

    NavHost(navController = navigationController, startDestination = "start_screen"){
        composable(route = "start_screen"){
            StartScreen()
        }
        composable(route = "expo_screen"){
            Expo_screen()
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
fun StartScreen(){
    Surface(
        modifier = Modifier.fillMaxSize()
    ){
        //maybe put in a box to render an image beneath the text?
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxHeight()
        ){
            Text(
                text = "(American)",
                fontSize = 12.sp
            )
            Text(
                text = "Woodcock",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Crusaders",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))
            //if else statement here, either showing a button if logged in,
            //otherwise, show text saying "log in"

            //if logged in, show list of other user's and their times,
            //otherwise, button to log in, will need to ask for username somehow, and verify if account exists
            //if account exists, use that one's stuff, otherwise add new one to DataManager class
        }
    }
}

@Composable
fun Expo_screen(){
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