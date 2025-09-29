package com.example.semana6_1_room.model.view

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.semana6_1_room.model.beans.Student
import com.example.semana6_1_room.viewmodel.UserViewModel

@Composable
fun Home(viewModel: UserViewModel, context: Context, saveScreen: NavHostController) {

    Column(
        modifier = Modifier
            .padding(30.dp)
            .fillMaxSize()
            .padding(vertical = 50.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        var textName by remember { mutableStateOf("") }
        var textAge by remember { mutableStateOf("") }
        var textEmail by remember { mutableStateOf("") }

        Text(
            text = "CRUD - ROOM",
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            color = Color.Blue
        )

        OutlinedTextField(
            value = textName,
            onValueChange = { textName = it },
            label = { Text("Name") },
            modifier = Modifier
                .padding(7.dp)
                .fillMaxWidth()
                .padding(vertical = 15.dp),
            placeholder = { Text("Enter name") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = Color.Blue
                )
            }
        )

        OutlinedTextField(
            value = textAge,
            onValueChange = { textAge = it },
            label = { Text("Age") },
            modifier = Modifier
                .padding(7.dp)
                .fillMaxWidth()
                .padding(vertical = 15.dp),
            placeholder = { Text("Enter Age") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    tint = Color.Blue
                )
            }
        )

        OutlinedTextField(
            value = textEmail,
            onValueChange = { textEmail = it },
            label = { Text("Email") },
            modifier = Modifier
                .padding(7.dp)
                .fillMaxWidth()
                .padding(vertical = 15.dp),
            placeholder = { Text("Enter email") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.MailOutline,
                    contentDescription = null,
                    tint = Color.Blue
                )
            }
        )

        OutlinedButton(
            onClick = {
                val student = Student(
                    null,
                    textName.toString(),
                    textAge.toString(),
                    textEmail.toString()
                )
                viewModel.insertStudent(context, student)

                textName = ""
                textAge = ""
                textEmail = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
        ) {

            Text(
                text = "Save User",
                color = Color.White
            )

        }

    }
}