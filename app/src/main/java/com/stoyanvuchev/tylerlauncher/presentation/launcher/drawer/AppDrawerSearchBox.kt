/*
 * MIT License
 *
 * Copyright (c) 2026 Stoyan Vuchev
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES, OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.stoyanvuchev.tylerlauncher.presentation.launcher.drawer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.stoyanvuchev.tylerlauncher.R
import com.stoyanvuchev.tylerlauncher.presentation.ui.LocalHazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

@Composable
fun AppDrawerSearchBox(
    queryText: () -> String,
    onQueryText: (String) -> Unit
) {

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val isSearchFieldTextEmpty by remember {
        derivedStateOf { queryText().isEmpty() }
    }

    val onShowKeyboard = remember<() -> Unit> {
        {
            focusRequester.requestFocus(FocusDirection.Next)
            keyboardController?.show()
        }
    }

    Box(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(0.dp)
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onShowKeyboard
            )
    ) {

        Box(
            modifier = Modifier
                .padding(16.dp)
                .matchParentSize()
                .clip(shape = MaterialTheme.shapes.extraSmall)
                .hazeEffect(
                    state = LocalHazeState.current,
                    style = HazeStyle(
                        backgroundColor = Color(0xFF030E3C),
                        tint = HazeTint(
                            color = LocalContentColor.current.copy(.04f)
                                .compositeOver(Color(0x80030E3C))
                        ),
                        blurRadius = 24.dp
                    )
                )
                .border(
                    width = 1.dp,
                    color = LocalContentColor.current.copy(0.06f),
                    shape = MaterialTheme.shapes.extraSmall
                )
        )

        BasicTextField(
            value = queryText(),
            onValueChange = remember {
                { onQueryText(it) }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 30.dp, end = 56.dp)
                .focusRequester(focusRequester),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = LocalContentColor.current
            ),
            maxLines = 1,
            cursorBrush = SolidColor(LocalContentColor.current),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus(true)
                    focusRequester.freeFocus()
                    keyboardController?.hide()
                }
            ),
            decorationBox = { innerTextField ->

                Box(
                    modifier = Modifier
                        .padding(vertical = 28.dp, horizontal = 0.dp)
                ) {

                    androidx.compose.animation.AnimatedVisibility(
                        visible = isSearchFieldTextEmpty,
                        enter = fadeIn(animationSpec = spring()),
                        exit = fadeOut(animationSpec = spring())
                    ) {
                        Text(
                            text = "Search apps",
                            color = LocalContentColor.current.copy(.67f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }

                    innerTextField()

                }

            }
        )

        AnimatedContent(
            modifier = Modifier
                .padding(end = 17.dp)
                .size(40.dp)
                .align(Alignment.CenterEnd),
            targetState = isSearchFieldTextEmpty,
            transitionSpec = { fadeIn() + scaleIn() togetherWith scaleOut() + fadeOut() },
            contentAlignment = Alignment.Center
        ) { isEmpty ->

            if (isEmpty) {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onShowKeyboard
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.search_outlined),
                        contentDescription = null,
                        tint = Color.White.copy(.67f)
                    )

                }

            } else {

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = remember { { onQueryText("") } }
                        ),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.close_outlined),
                        contentDescription = null,
                        tint = Color.White.copy(.67f)
                    )

                }

            }

        }

    }

}