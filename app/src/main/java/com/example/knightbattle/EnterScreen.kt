package com.example.knightbattle

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController



var playerName: String = ""
@Composable
fun EnterScreen(navController: NavController, viewModel: MyViewModel) {

    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.knightentry), contentDescription = null, modifier = Modifier.padding(bottom = 10.dp))

        Text("Enter Ye Name", color = Color.White, style = MaterialTheme.typography.titleLarge)

        TextField(value = viewModel.query.value, onValueChange = {viewModel.query.value = it}, modifier = Modifier.padding(10.dp))


        Button(onClick = {navController.navigate(route = Screen.Main.route); playerName = viewModel.query.value}, colors = ButtonDefaults.buttonColors(Color.DarkGray)) {
            Text(text = "Battle Thine Enemy")
        }

    }
}




@Composable
@Preview (showBackground = true)
fun PreviewScreen() {
    EnterScreen(navController = rememberNavController(), viewModel())
}