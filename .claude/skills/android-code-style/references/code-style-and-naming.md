# Code Style and Naming Conventions


### Naming Conventions

```kotlin
// Classes: PascalCase
class UserListFragment
class UserListViewModel
class UserRepository

// Functions/methods: camelCase
fun loadUsers()
fun getUserById(id: String)
fun onCreateView()

// Properties (var / val without const): camelCase — including private members and top level
var userName: String
var isLoading: Boolean
private val userRepository: UserRepository
private var selectedTabIndex: Int = 0

// Compile-time constants (const val): UPPER_SNAKE_CASE only
// Only uppercase letters, digits and underscores; no camelCase names such as ~~autoDialogWaitMs~~.
// Rationale: Kotlin Style Guide, Detekt rule *ConstNaming*, common ktlint/IDE inspections.
// const val only for true compiler constants (primitives/String); otherwise a regular val in camelCase.
object Timeouts {
    private const val AUTO_DIALOG_WAIT_MS = 2500L
    const val DEFAULT_NETWORK_TIMEOUT_MS = 5000L
}
companion object {
    private const val ARG_USER_ID = "arg_user_id"
    const val MAX_RETRY_ATTEMPTS = 3
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val EXTRA_USER_ID = "extra_user_id"
}

// Sealed Classes: PascalCase
sealed class UiState
sealed class NavigationEvent

// Data Classes: PascalCase
data class User(
    val id: String,
    val email: String
)

// Interfaces: PascalCase
interface UserRepository
interface ApiService

// Enums: PascalCase
enum class UserRole {
    ADMIN, USER, GUEST
}
```

### Package Structure and Folder Path

- **`package` must match the folder structure:** The `package` line must correspond exactly to the file's directory path below the respective source root. Every package segment is a subfolder (example: file in `…/com/example/app/ui/home/HomeActivity.kt` → `package com.example.app.ui.home`). The same applies to `src/test/java` and `src/androidTest/java`.
- **No package mismatch:** A class must not be declared in a package that differs from its path. When moving files, always adjust the directory, the `package` declaration and affected imports.
- **Logical package layout** (feature/layer) remains — it must be reflected in the folder hierarchy.

```kotlin
// ✅ Good: Feature-based package structure (folder = package path)
package com.example.app.ui.feature.user
package com.example.app.ui.feature.auth
package com.example.app.domain.usecase
package com.example.app.data.repository
```

### Imports

- **No unneeded imports:** Every `import` line must actually be used in the file. Before reviews and commits, run "Optimize Imports" in the IDE or make sure the project tooling (e.g. ktlint, Detekt rule *UnusedImports*) passes without complaints.
- **Do not leave dead imports** behind after refactorings; they confuse readers and can trigger warnings or CI failures.

### No Ad-Hoc Scripts in the Repository

- Using loose helper and bulk-editing scripts (e.g. under `scripts/`, `tools/` or comparable project directories) for ongoing code maintenance, documentation maintenance or as a mandatory step in reviews or CI is **forbidden**. Source and resource changes are made **directly in the IDE** or via **versioned Gradle tasks and official plugins** (Android Gradle Plugin, Kotlin, ktlint, Detekt, license report plugin etc.), not via one-off scripts maintained alongside the build system.
- Add **no new** scripts of this kind to the repository. Existing scripts are technical debt and should be converted into Gradle tasks or removed when the opportunity arises.
- **Exceptions** only after explicit team agreement, with a named maintainer and documentation in the **official** build location (e.g. `build.gradle.kts`), not as undocumented extra files.

### Extension Functions

```kotlin
// ✅ Good: Extension functions for frequent operations
fun View.show() {
    visibility = View.VISIBLE
}

fun View.hide() {
    visibility = View.GONE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun Fragment.showSnackbar(message: String) {
    view?.let {
        Snackbar.make(it, message, Snackbar.LENGTH_SHORT).show()
    }
}

// ✅ Good: Extension functions for collections
fun <T> List<T>.secondOrNull(): T? {
    return if (size >= 2) this[1] else null
}

// ✅ Good: Extension functions for String
fun String.isValidEmail(): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(this).matches()
}
```

### Null-Safety

```kotlin
// ✅ Good: Safe calls / Elvis operator
val user = userRepository.findById(id)
    ?: throw IllegalArgumentException("User not found")

// ✅ Good: let with null check
userRepository.findByIdOrNull(id)?.let { user ->
    // Processing
}

// ✅ Good: Safe call chain
val email = user?.roles?.firstOrNull()?.name

// ✅ Good: Elvis operator with default
val displayName = user?.firstName ?: "Unknown"

// ✅ Good: Not-null assertion only when absolutely safe
val user = userRepository.findById(id)!! // Only when 100% sure!
```

### Constants

**Naming rule:** `const val` is always `UPPER_SNAKE_CASE` (see [Naming Conventions](#naming-conventions)). Runtime `val` values (e.g. from `TimeUnit.toMillis`) stay camelCase.

```kotlin
// ✅ Good: Constants in companion object
class UserListFragment : Fragment() {
    companion object {
        private const val ARG_USER_ID = "arg_user_id"
        private const val REQUEST_CODE_EDIT = 100
        
        fun newInstance(userId: String): UserListFragment {
            return UserListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_USER_ID, userId)
                }
            }
        }
    }
}

// ✅ Good: App-wide constants
object AppConstants {
    const val DATABASE_NAME = "app_database"
    const val PREF_NAME = "app_preferences"
    const val DEFAULT_TIMEOUT_MS = 5000L
    const val MAX_RETRY_ATTEMPTS = 3
}
```

### Comments

```kotlin
// ✅ Good: Comments explain WHY, not WHAT
// Use Room for an offline-first strategy and better performance
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase()

// ✅ Good: Comments for complex business logic
// Lock the account for 15 minutes after 5 failed attempts
// This prevents brute-force attacks without locking users out for too long
if (failedLoginAttempts >= AppConstants.MAX_FAILED_LOGIN_ATTEMPTS) {
    accountLockedUntil = System.currentTimeMillis() + 
        AppConstants.ACCOUNT_LOCK_DURATION_MS
}

// ✅ Good: TODO comments with context
// TODO: Implement rate limiting per IP address (ticket #123)
// Currently limiting is only per user account

// ❌ Bad: Comments that repeat the obvious
// Set the value to 5
val maxAttempts = 5

// ❌ Bad: Commented-out code
// val oldValue = calculateOldValue()
```

### Class Documentation

```kotlin
/**
 * Fragment that displays a list of users
 * 
 * Provides functionality for:
 * - Displaying the user list
 * - Navigation to user details
 * - Pull-to-Refresh
 * 
 * **Lifecycle**: The ViewModel survives configuration changes.
 * 
 * @author Project Team
 * @since 1.0.0
 * @see UserListViewModel
 * @see UserAdapter
 */
class UserListFragment : Fragment() { }
```

### Method Documentation

The following is mandatory for all documented functions:

- Specify `@param` for **all** parameters.
- Always specify `@return` if the function has a return value.
- Do not use `@return` for `Unit`/`void`.

```kotlin
/**
 * Loads the user list from the repository.
 * 
 * Shows a loading indicator while loading.
 * On success the list is updated, on failure an
 * error message is shown.
 * 
 * **Thread-Safety**: This method is thread-safe and can be called
 * from any thread. UI updates are automatically
 * dispatched to the main thread.
 * 
 * @throws NetworkException if there is no network connection
 * @throws RepositoryException if the repository returns an error
 * 
 * @param forceRefresh `true` to bypass the cache and reload data from the backend.
 * @return List of loaded users in the order of the repository response.
 * 
 * @since 1.0.0
 */
private fun loadUsers(forceRefresh: Boolean): List<User> { TODO() }
```

---

