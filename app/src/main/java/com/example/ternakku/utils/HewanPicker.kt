package com.example.ternakku.utils

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PickerGreen = Color(0xFF244B25)
private val PickerLeaf = Color(0xFF54792E)
private val PickerWhite = Color(0xFFFFFCF5)
private val PickerSage = Color(0xFFDFE9A6)
private val PickerBrown = Color(0xFF925527)

@Composable
fun HewanPicker(
    selected: String,
    onSelected: (String) -> Unit,
    onDismiss: () -> Unit,
    options: List<String> = daftarJenisHewan,
    title: String = "Pilih Jenis Hewan"
) {

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredOptions = options.filter {
        it.contains(
            searchQuery.trim(),
            ignoreCase = true
        )
    }

    AlertDialog(

        onDismissRequest = onDismiss,

        containerColor = PickerWhite,

        shape = RoundedCornerShape(22.dp),

        title = {
            Text(
                text = title,
                color = PickerGreen,
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedTextField(

                    value = searchQuery,

                    onValueChange = {
                        searchQuery = it
                    },

                    placeholder = {
                        Text("Cari pilihan...")
                    },

                    singleLine = true,

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PickerLeaf,
                        unfocusedBorderColor = PickerBrown.copy(
                            alpha = 0.4f
                        ),
                        focusedTextColor = PickerGreen,
                        unfocusedTextColor = PickerGreen,
                        cursorColor = PickerGreen
                    )
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "${filteredOptions.size} pilihan",
                    fontSize = 12.sp,
                    color = PickerLeaf
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                LazyColumn(

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(5.dp),

                    userScrollEnabled = true

                ) {

                    items(filteredOptions) { item ->

                        val isSelected = item.equals(
                            selected,
                            ignoreCase = true
                        )

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(10.dp)
                                )
                                .background(
                                    if (isSelected) {
                                        PickerSage
                                    } else {
                                        PickerWhite
                                    }
                                )
                                .clickable {
                                    onSelected(item)
                                }
                                .heightIn(min = 48.dp)
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 10.dp
                                ),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.SpaceBetween

                        ) {

                            Text(
                                text = item,
                                color = PickerGreen,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Normal
                                }
                            )

                            if (isSelected) {

                                FarmNavigationIcon(
                                    type = "check",
                                    color = PickerGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (filteredOptions.isEmpty()) {

                        item {

                            Text(
                                text = "Pilihan tidak ditemukan.",
                                color = PickerBrown,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Batal",
                    color = PickerBrown
                )
            }
        }
    )
}