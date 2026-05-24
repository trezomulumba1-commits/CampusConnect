package com.campus.connect.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.campus.connect.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    initials: String,
    studentNumber: String,
    onCancel: () -> Unit,
    onComplete: (String, Int, Int) -> Unit
) {
    var selectedFaculty by remember { mutableStateOf("Engineering & IT") }
    var selectedYear by remember { mutableIntStateOf(2) } // Default to Year 2 for better visual hint
    var selectedSemester by remember { mutableIntStateOf(1) }

    val faculties = listOf(
        "Engineering & IT", 
        "Health Sciences", 
        "Law & Social Sciences", 
        "Business & Management",
        "Arts & Media"
    )
    var facultyExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp)
    ) {
        // Top Navigation (Cancel Option)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onCancel) {
                Text("CANCEL", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 2.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            "Initialization",
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-1.8).sp,
            color = PureBlack
        )
        
        Text(
            "Select your academic parameters to setup your campus account.",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, bottom = 40.dp)
        )

        // Read-Only Identity Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceLight, RoundedCornerShape(20.dp))
                .border(2.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                .padding(24.dp)
        ) {
            Text("VERIFIED STUDENT ID (LOCKED)", fontSize = 10.sp, fontWeight = FontWeight.Black, color = SageGreen, letterSpacing = 1.5.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("$initials - $studentNumber", fontSize = 21.sp, fontWeight = FontWeight.Black, color = PureBlack)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Interactive Selector: Faculty
        Text("SELECT FACULTY", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 1.5.sp)
        ExposedDropdownMenuBox(
            expanded = facultyExpanded,
            onExpandedChange = { facultyExpanded = it },
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        ) {
            TextField(
                value = selectedFaculty,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Choose Faculty") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = facultyExpanded) },
                colors = ExposedDropdownMenuDefaults.textFieldColors(
                    focusedContainerColor = SurfaceLight,
                    unfocusedContainerColor = SurfaceLight,
                    focusedIndicatorColor = PureBlack,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = facultyExpanded,
                onDismissRequest = { facultyExpanded = false }
            ) {
                faculties.forEach { faculty ->
                    DropdownMenuItem(
                        text = { Text(faculty, fontWeight = FontWeight.Bold) },
                        onClick = {
                            selectedFaculty = faculty
                            facultyExpanded = false
                        }
                    )
                }
            }
        }

        // Interactive Selector: Year & Semester
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("YEAR", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 1.5.sp)
                YearSemesterSelector(value = selectedYear, onValueChange = { selectedYear = it }, range = 1..4)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("SEMESTER", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Gray, letterSpacing = 1.5.sp)
                YearSemesterSelector(value = selectedSemester, onValueChange = { selectedSemester = it }, range = 1..2)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onComplete(selectedFaculty, selectedYear, selectedSemester) },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
        ) {
            Text("Complete Setup", fontSize = 16.sp, fontWeight = FontWeight.Black, color = PureWhite, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun YearSemesterSelector(value: Int, onValueChange: (Int) -> Unit, range: IntRange) {
    Row(
        modifier = Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .height(56.dp)
            .background(SurfaceLight, RoundedCornerShape(12.dp))
            .border(2.dp, Color.LightGray.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        range.forEach { i ->
            TextButton(
                onClick = { onValueChange(i) },
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (value == i) PureBlack else Color.Transparent
                )
            ) {
                Text(
                    i.toString(),
                    color = if (value == i) Color.White else PureBlack,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
