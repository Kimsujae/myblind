package com.example.myblind.presenter.ui

import androidx.activity.viewModels
import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myblind.data.repository.ContentRepositoryImpl
import com.example.myblind.data.source.local.dao.ContentDao
import com.example.myblind.di.DaoModule
import com.example.myblind.domain.model.Content
import com.example.myblind.domain.repository.ContentRepository
import com.example.myblind.domain.usecase.ContentUseCase
import com.example.myblind.presenter.viewmodel.InputViewModel
import com.example.myblind.presenter.viewmodel.MainViewModel
import com.example.myblind.ui.theme.MyblindTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min



@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyblindTheme {
                val viewModel_m: MainViewModel by viewModels()
                val viewModel_I: InputViewModel by viewModels()
                Log.d("메인액티비티","시작")
                val navController = rememberNavController()
                MyNavigationHost(navController = navController)
            }
        }
    }

}

object AppDestination {
    const val MAIN = "main"
    const val INPUT = "input"
}

@Composable
fun MyNavigationHost(navController: NavHostController ,viewModel_M: MainViewModel = hiltViewModel(),viewModel_I: InputViewModel=hiltViewModel()) {
    NavHost(navController = navController, startDestination = AppDestination.MAIN) {
        composable(AppDestination.MAIN) {
            MainView(navController,viewModel_M)
        }
        composable(AppDestination.INPUT) {
            InputView(navController,viewModel_I)
        }
    }
}

@SuppressLint("StateFlowValueCalledInComposition")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainView(navController: NavHostController,viewModel_M: MainViewModel) {

    Log.d("메인뷰","시작")


    val viewModel: MainViewModel = viewModel_M
    val contentListState by viewModel.contentList.collectAsStateWithLifecycle(initialValue = emptyList())
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope() // 스낵바를 띄우기 위한 코루틴 스코프

    //data 로딩상태 관찰
    val isLoadingFromViewModel by viewModel.isLoading.collectAsStateWithLifecycle(initialValue = true)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDelete by remember { mutableStateOf<Any?>(null) }


    var isLoading by remember { mutableStateOf(true) }
    var currentProgress by remember { mutableStateOf(0f) }
    val totalLoadingTime = 5000L
    val updateInterval = 50L
    LaunchedEffect(Unit) {
        Log.d("!doneEvent", viewModel.doneEvent.toString())
        Log.d("!viewmodel", viewModel.contentList.value.toString())
        viewModel.doneEvent.collect { (showToast, message) ->
            if (showToast) {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }

//        if (isLoading) {
//            var elapsedTime = 0L
//            while (elapsedTime < totalLoadingTime) {
//                delay(updateInterval)
//                elapsedTime += updateInterval
//                currentProgress = min(1f, elapsedTime.toFloat() / totalLoadingTime)
//
//            }
//            isLoading = false
//        }

    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("TopAppBar", style = TextStyle(fontWeight = Bold)) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate(AppDestination.INPUT) }) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "add")
            }
        }, snackbarHost = { SnackbarHost(snackbarHostState) }
    )
    { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoadingFromViewModel -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(50.dp),
                        color = Color.Green,
                        trackColor = Color.LightGray
                    )
                }

                contentListState.isEmpty() -> {
                    Text("표시할 내용이 없습니다.")
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .align(Alignment.TopStart)
                    ) {
                        items(
                            items = contentListState, key = { item -> item.id!! }
                        ) { currentItem ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        itemToDelete = currentItem
                                        showDeleteDialog = true
                                    }
                                    .padding(vertical = 8.dp)
                            )
                            {
                                Text(
                                    text = currentItem.title,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = Bold
                                )
                                Text(
                                    text = currentItem.content,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Thin
                                )
                                Text(
                                    text = currentItem.category,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Light,
                                    color = Color.Red
                                )
                                Spacer(
                                    modifier = Modifier
                                        .height(1.dp)
                                        .fillMaxWidth()
                                        .background(color = Color.White)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Favorite,
                                        contentDescription = "tiny heart",
                                        modifier = Modifier.size(20.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = currentItem.likeCount.toString())
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Comment,
                                        contentDescription = "comment",
                                        modifier = Modifier.size(20.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = currentItem.commentCount.toString())
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = Icons.Filled.Visibility,
                                        contentDescription = "view",
                                        modifier = Modifier.size(20.dp),
                                        tint = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = currentItem.viewCount.toString())
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(text = currentItem.createdDate.toString())
                                    Spacer(modifier = Modifier.width(10.dp))

                                }
                                Spacer(
                                    modifier = Modifier
                                        .height(1.dp)
                                        .fillMaxWidth()
                                        .background(color = Color.White)
                                )

                            }


                        }
                    }

                }

            }
            if (showDeleteDialog && itemToDelete == null) {
                AlertDialog(
                    onDismissRequest = {
                        showDeleteDialog = false
                        itemToDelete = null
                    },
                    title = { Text("삭제 확인") },
                    text = {Text("이 항목을 삭제하시겠습니까")},
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.deleteItem(itemToDelete!! as Content)
                            showDeleteDialog =false
                            itemToDelete =null

                        }, colors = ButtonDefaults.textButtonColors(contentColor = Color.Red) ){
                            Text("삭제")}
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showDeleteDialog = false
                            itemToDelete = null
                        }) {
                            Text("취소")
                        }
                    }

                )
            }
        }
    }

}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputView(navController: NavHostController,viewModel_I: InputViewModel) {
    Log.d("입력뷰","시작")
    val viewModel: InputViewModel = viewModel_I
    val focusManager = LocalFocusManager.current
    var categoryText by remember { mutableStateOf("") }
    var titleText by remember { mutableStateOf("") }
    var contentText by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("TopAppBar", style = TextStyle(fontWeight = Bold)) }) },
//        floatingActionButton = {
//            FloatingActionButton(onClick = { navController.popBackStack()}) {
//                Icon(imageVector = Icons.Filled.Menu, contentDescription = "menu")
//            }
//        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    onValueChange = { categoryText = it },
                    value = categoryText,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("카테고리") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions {
                        focusManager.moveFocus(FocusDirection.Down)
                    },
                )
                OutlinedTextField(
                    onValueChange = { titleText = it },
                    value = titleText,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("제목") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                        capitalization = KeyboardCapitalization.Sentences //입력 대문자
                    ),
                    keyboardActions = KeyboardActions {
                        focusManager.moveFocus(FocusDirection.Down)
                    },

                    )
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    onValueChange = { contentText = it },
                    value = contentText,
                    singleLine = false,
                    placeholder = { Text("내용") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Done,
                        capitalization = KeyboardCapitalization.Sentences //입력 대문자

                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() }
                    ),
                )
                Spacer(Modifier.weight(1f))
                Button(
                    modifier = Modifier.fillMaxWidth(), colors = ButtonColors(
                        containerColor = Color.Green,
                        contentColor = Color.Green,
                        disabledContainerColor = Color.Green,
                        disabledContentColor = Color.Green
                    ), onClick = {
                        navController.navigate(
                            AppDestination.MAIN
                        )
                    }) {
                    Text(
                        "입력완료",
                        textAlign = TextAlign.Center,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }


        }
    }


}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyblindTheme {
//        InputView()
    }
}