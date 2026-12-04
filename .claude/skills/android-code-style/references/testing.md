# Testing


### Testing Principles

#### Test Pyramid

```
        /\
       /  \
      / E2E \        Few, slow, expensive tests
     /--------\
    /          \
   / Integration \   Some, medium tests
  /--------------\
 /                \
/    Unit Tests    \  Many, fast, cheap tests
/------------------\
```

**Distribution:**
- **70% unit tests**: Fast, isolated, test individual units
- **20% integration tests**: Test interactions between components
- **10% E2E tests**: Test complete user flows

#### Arrange-Act-Assert Pattern

**Always use** it where sensible to structure tests clearly:

- **Arrange**: Prepare test data, configure mocks, initialization
- **Act**: Execute the action under test
- **Assert**: Check results, validate behavior

#### Documentation in Tests (DOC-01)

KDoc is a **MUST** in tests too: test classes, test methods and private test helpers get a KDoc block (English, WHY). Arrange-Act-Assert sections **SHOULD** be marked with comments. Details: [`code-documentation`](../../code-documentation/SKILL.md).

### Unit Tests

#### Use Case Tests

```kotlin
// ✅ Good: Use case test with Arrange-Act-Assert pattern
@ExtendWith(MockitoExtension::class)
class GetUserListUseCaseTest {
    
    @Mock
    private lateinit var userRepository: UserRepository
    
    @InjectMocks
    private lateinit var getUserListUseCase: GetUserListUseCase
    
    @Test
    fun `should return success when users are loaded successfully`() = runTest {
        // Arrange: prepare test data and mock behavior
        val expectedUsers = listOf(
            User(id = "1", email = "user1@example.com", firstName = "User", lastName = "One"),
            User(id = "2", email = "user2@example.com", firstName = "User", lastName = "Two")
        )
        whenever(userRepository.getUsers()).thenReturn(expectedUsers)
        
        // Act: execute use case
        val result = getUserListUseCase()
        
        // Assert: check result
        assertTrue(result.isSuccess())
        assertEquals(expectedUsers, (result as Result.Success).data)
        verify(userRepository).getUsers()
    }
    
    @Test
    fun `should return error when repository throws exception`() = runTest {
        // Arrange: exception for the error case
        val exception = Exception("Network error")
        whenever(userRepository.getUsers()).thenThrow(exception)
        
        // Act: execute use case
        val result = getUserListUseCase()
        
        // Assert: error is returned
        assertTrue(result.isError())
        assertEquals(exception, (result as Result.Error).exception)
    }
}
```

#### ViewModel Tests

```kotlin
// ✅ Good: ViewModel test with Arrange-Act-Assert pattern
@ExtendWith(MockitoExtension::class)
class UserListViewModelTest {
    
    @Mock
    private lateinit var getUserListUseCase: GetUserListUseCase
    
    private lateinit var viewModel: UserListViewModel
    
    @BeforeEach
    fun setUp() {
        viewModel = UserListViewModel(
            getUserListUseCase = getUserListUseCase,
            savedStateHandle = SavedStateHandle()
        )
    }
    
    @Test
    fun `should emit loading state when loading users`() = runTest {
        // Arrange: mock behavior
        val users = listOf(User(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
        whenever(getUserListUseCase()).thenReturn(Result.Success(users))
        
        // Act: call ViewModel method
        viewModel.loadUsers()
        
        // Assert: check UI state
        val uiState = viewModel.uiState.value
        assertTrue(uiState is UserListUiState.Success)
        assertEquals(users, (uiState as UserListUiState.Success).users)
    }
    
    @Test
    fun `should emit error state when loading fails`() = runTest {
        // Arrange: error case
        val exception = Exception("Network error")
        whenever(getUserListUseCase()).thenReturn(Result.Error(exception))
        
        // Act: call ViewModel method
        viewModel.loadUsers()
        
        // Assert: error state is emitted
        val uiState = viewModel.uiState.value
        assertTrue(uiState is UserListUiState.Error)
        assertEquals("Network error", (uiState as UserListUiState.Error).message)
    }
}
```

#### Repository Tests

```kotlin
// ✅ Good: Repository test with Arrange-Act-Assert pattern
@ExtendWith(MockitoExtension::class)
class UserRepositoryImplTest {
    
    @Mock
    private lateinit var remoteDataSource: UserRemoteDataSource
    
    @Mock
    private lateinit var localDataSource: UserLocalDataSource
    
    @Mock
    private lateinit var userMapper: UserMapper
    
    @InjectMocks
    private lateinit var repository: UserRepositoryImpl
    
    @Test
    fun `should return users from remote when available`() = runTest {
        // Arrange: test data
        val remoteUsers = listOf(UserDto(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
        val domainUsers = listOf(User(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
        
        whenever(localDataSource.getUsers()).thenReturn(emptyList())
        whenever(remoteDataSource.getUsers()).thenReturn(remoteUsers)
        whenever(userMapper.toDomainList(remoteUsers)).thenReturn(domainUsers)
        
        // Act: call repository method
        val result = repository.getUsers()
        
        // Assert: remote data is returned
        assertEquals(domainUsers, result)
        verify(remoteDataSource).getUsers()
        verify(localDataSource).saveUsers(remoteUsers)
    }
    
    @Test
    fun `should return local users when remote fails`() = runTest {
        // Arrange: error case
        val localUsers = listOf(UserEntity(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
        val domainUsers = listOf(User(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
        
        whenever(localDataSource.getUsers()).thenReturn(localUsers)
        whenever(remoteDataSource.getUsers()).thenThrow(IOException("Network error"))
        whenever(userMapper.toDomainList(localUsers)).thenReturn(domainUsers)
        
        // Act: call repository method
        val result = repository.getUsers()
        
        // Assert: local data is returned
        assertEquals(domainUsers, result)
        verify(localDataSource).getUsers()
    }
}
```

### Integration Tests

```kotlin
// ✅ Good: Room database integration test
@RunWith(AndroidJUnit4::class)
class UserDaoTest {
    
    private lateinit var database: AppDatabase
    private lateinit var userDao: UserDao
    
    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(
            context,
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        userDao = database.userDao()
    }
    
    @After
    fun tearDown() {
        database.close()
    }
    
    @Test
    fun insertAndGetUser() = runTest {
        // Arrange: test data
        val user = UserEntity(
            id = "1",
            email = "test@example.com",
            firstName = "Test",
            lastName = "User"
        )
        
        // Act: insert and retrieve user
        userDao.insertUser(user)
        val retrievedUser = userDao.getUserById("1")
        
        // Assert: user was stored correctly
        assertNotNull(retrievedUser)
        assertEquals(user.id, retrievedUser?.id)
        assertEquals(user.email, retrievedUser?.email)
    }
}
```

### Instrumented Tests (UI Tests)

```kotlin
// ✅ Good: Fragment test with Arrange-Act-Assert pattern
@RunWith(AndroidJUnit4::class)
@LargeTest
class UserListFragmentTest {
    
    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)
    
    @Test
    fun shouldDisplayUserList() {
        // Arrange: Fragment is created automatically
        
        // Act: wait for Fragment
        onView(withId(R.id.recyclerViewUsers))
            .check(matches(isDisplayed()))
        
        // Assert: RecyclerView is visible
        onView(withId(R.id.recyclerViewUsers))
            .check(matches(hasChildCount(greaterThan(0))))
    }
    
    @Test
    fun shouldShowErrorWhenLoadingFails() {
        // Arrange: Fragment with mock ViewModel
        
        // Act: simulate error
        
        // Assert: error message is displayed
        onView(withText(R.string.error_network))
            .check(matches(isDisplayed()))
    }
}
```

### Test Doubles (Fakes vs Mocks)

```kotlin
// ✅ Good: Fake implementation instead of mock (recommended)
class FakeUserRepository : UserRepository {
    private val users = mutableListOf<User>()
    
    override suspend fun getUsers(): List<User> {
        return users.toList()
    }
    
    override suspend fun getUserById(id: String): User? {
        return users.find { it.id == id }
    }
    
    override suspend fun createUser(user: User): Result<User> {
        users.add(user)
        return Result.Success(user)
    }
    
    fun addUser(user: User) {
        users.add(user)
    }
    
    fun clear() {
        users.clear()
    }
}

// Usage in tests
@Test
fun `should return users from fake repository`() = runTest {
    // Arrange: fake repository with test data
    val fakeRepository = FakeUserRepository()
    fakeRepository.addUser(User(id = "1", email = "test@example.com", firstName = "Test", lastName = "User"))
    
    val useCase = GetUserListUseCase(fakeRepository)
    
    // Act: execute use case
    val result = useCase()
    
    // Assert: check result
    assertTrue(result.isSuccess())
    assertEquals(1, (result as Result.Success).data.size)
}
```

### Testing Best Practices Checklist

#### General
- [ ] Tests are fully isolated and can run in any order
- [ ] Tests run quickly (< 1 second for unit tests)
- [ ] Test names clearly describe the expected functionality
- [ ] Tests use meaningful test data
- [ ] Tests have a clear Arrange-Act-Assert structure with comments
- [ ] Tests test a behavior, not the implementation
- [ ] Tests share no state between test runs

#### Unit Tests
- [ ] Unit tests mock all external dependencies
- [ ] Tests use fakes instead of mocks where possible
- [ ] Tests cover both success and error cases
- [ ] The Arrange-Act-Assert pattern is applied consistently

#### Integration Tests
- [ ] Integration tests use an in-memory database
- [ ] Tests test interactions between components
- [ ] Tests use @Before and @After for setup/cleanup

#### UI Tests
- [ ] UI tests use Espresso for UI interactions
- [ ] Tests use data-testid attributes for stable selectors
- [ ] Tests are stable and not flaky

### Gradle / Runner Setup (AST testing-setup)

**MUST for instrumented tests:**

```kotlin
// app/build.gradle.kts
android {
    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}
```

```kotlin
// Custom runner — androidTest, only if tests need their own Application class
class CustomTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?,
    ): Application = super.newApplication(cl, TestApplication::class.java.name, context)
}
```

**SHOULD:**

- `testOptions { unitTests.isIncludeAndroidResources = true }` only if Robolectric/resources are needed.
- Separate `androidTest` / `test` source sets; no production secrets in test `BuildConfig`.
- Maestro/E2E: separate folder `maestro/` — do not mix with the JUnit setup.

**No 80% coverage obligation** — quality through the pyramid and AAA (see above).

### Mutation Testing (PIT)

PIT measures **test strength**, not just line coverage. Scope: domain/use cases in JVM modules (`src/test`).

- Reference: [rogervinas/mutation-testing](https://github.com/rogervinas/mutation-testing), [pitest.org](https://pitest.org)
- Do **not** apply to Compose UI or `androidTest`

---

