# UI Layer – XML (View System)


**Scope:** All screens implemented with **XML layouts**, **Activities**, **Fragments**, and **ViewBinding** (see `viewBinding` in the app module's `build.gradle.kts`).

**Not here:** Declarative UI with Jetpack Compose → [Jetpack Compose rules](ui-jetpack-compose.md).

**Shared rules** (MVVM, domain/data, tests) are in the other chapters of this document. This chapter contains only **View/XML-specific** binding requirements.

### Legend of obligation levels

| Level | Meaning |
|-------|---------|
| **MUST** | Mandatory. Deviation only after team agreement and documentation in the PR. |
| **SHOULD** | Default rule. Justify deviation in the PR. |
| **MUST NOT** | Forbidden. |

---

### XML-01: Gradle and build features

| ID | Rule |
|----|------|
| XML-01.1 | **MUST** keep `viewBinding { enabled = true }` (or `buildFeatures { viewBinding = true }`) enabled in the app module. |
| XML-01.2 | **MUST NOT** use `findViewById()` or Kotlin Synthetics for new UI. |
| XML-01.3 | **MUST NOT** introduce **Data Binding** for new screens as long as the app is standardized on ViewBinding (do not expand existing Data Binding). |
| XML-01.4 | **SHOULD** create new layout files under `app/src/main/res/layout/`; for the naming scheme see XML-02. |

---

### XML-02: Layout files and naming

| ID | Rule |
|----|------|
| XML-02.1 | **MUST** have a separate layout per screen/dialog: `activity_<feature>.xml`, `fragment_<feature>.xml`, `dialog_<name>.xml`, `bottom_sheet_<name>.xml`. |
| XML-02.2 | **MUST** name list entries `item_<entity>.xml` or `lst_item_<entity>.xml` (keep an existing `lst_item_*` convention in the app). |
| XML-02.3 | **MUST** name view IDs in **camelCase** with a type prefix: `textViewTitle`, `recyclerViewRecipes`, `buttonSave`, `progressBarLoading`, `imageViewCover`. |
| XML-02.4 | **MUST** reference visible texts via `@string/...`; **MUST NOT** hardcode user-visible strings in XML (except `tools:*`). |
| XML-02.5 | **MUST** take spacing and text sizes from `@dimen/...` or theme attributes; **MUST NOT** duplicate arbitrary `16dp`/`14sp` if dimens already exist. |
| XML-02.6 | **MUST** use the `tools:` namespace for design-time preview (`tools:text`, `tools:listitem`, `tools:visibility`); **MUST NOT** use `tools:` attributes in runtime logic. |

#### Root layout and containers

| ID | Rule |
|----|------|
| XML-02.7 | **SHOULD** use `ConstraintLayout` as the root container (flat hierarchy, one measure pass). |
| XML-02.8 | **MUST NOT** deeply nest `LinearLayout`/`RelativeLayout` (> 3 levels without a compelling reason). |
| XML-02.9 | **MUST** use width/height `0dp` (`match_constraint`) in `ConstraintLayout` when the view is stretched between constraints. |
| XML-02.10 | **MUST** constrain every view in `ConstraintLayout` horizontally **and** vertically (or deliberately in a chain); **MUST NOT** leave "dangling" views without constraints. |
| XML-02.11 | **SHOULD** set `layout_width`/`layout_height` to `match_parent` only at the root or when full area is intended; otherwise `wrap_content` or `0dp` + constraints. |

#### Layout performance

| ID | Rule |
|----|------|
| XML-02.12 | **MUST NOT** use `layout_weight` in deeply nested `LinearLayout`s as the standard layout for large screens. |
| XML-02.13 | **SHOULD** avoid `android:overScrollMode` and unnecessary elevation/shadows when not design-relevant (overdraw). |
| XML-02.14 | **MUST** use `RecyclerView` for long lists; **MUST NOT** use a scrollable `LinearLayout` with many children. |

---

### XML-03: ViewBinding

| ID | Rule |
|----|------|
| XML-03.1 | **MUST** use the two-field pattern in Fragments: `private var _binding: XxxBinding? = null` and `private val binding get() = _binding!!`. |
| XML-03.2 | **MUST** set `_binding = null` in `onDestroyView()` (Fragment) or when the view is no longer valid. |
| XML-03.3 | **MUST NOT** store `binding` after `onDestroyView()` or use it in coroutines without a lifecycle check. |
| XML-03.4 | **MUST** pass `false` as the third argument in `inflate(inflater, container, false)` (Fragment). |
| XML-03.5 | **SHOULD** use an existing `BaseFragment` hierarchy if present. |
| XML-03.6 | **MUST NOT** cache views from the binding root and reuse them across screen rotation/view recreation. |

```kotlin
// ✅ Required pattern (Fragment)
class ExampleFragment : Fragment() {

    private var _binding: FragmentExampleBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentExampleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonSave.setOnClickListener { viewModel.onSaveClicked() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
```

```kotlin
// ❌ Forbidden: binding leak / no null in onDestroyView
class BadFragment : Fragment() {
    private lateinit var binding: FragmentExampleBinding
    override fun onCreateView(...): View {
        binding = FragmentExampleBinding.inflate(inflater, container, false)
        return binding.root
    }
}
```

---

### XML-04: Fragment and Activity lifecycle

| ID | Rule |
|----|------|
| XML-04.1 | **MUST** do UI setup in `onViewCreated` (Fragment), not in `onCreateView`. |
| XML-04.2 | **MUST** use `viewLifecycleOwner` for `lifecycleScope`, `repeatOnLifecycle`, and `Flow` collection in Fragments – **MUST NOT** use `lifecycleOwner` (Fragment lifecycle) for UI updates. |
| XML-04.3 | **MUST** collect Flows with `viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { … collect }`. |
| XML-04.4 | **MUST NOT** `observe()` `LiveData` without a lifecycle owner or after `onDestroyView` without removing the observer (prefer `Flow` in new code). |
| XML-04.5 | **MUST** set click listeners and adapters in `onViewCreated`; if needed, remove listeners in `onDestroyView` when the Fragment does not discard them anyway. |
| XML-04.6 | **MUST NOT** use `requireContext()`/`requireActivity()` in callbacks without checking `isAdded` when the response arrives asynchronously. |

```kotlin
// ✅ Required pattern: observe UI state
private fun observeViewModel() {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiState.collect { state ->
                render(state)
            }
        }
    }
}

private fun render(state: ExampleUiState) {
    binding.progressBar.isVisible = state.isLoading
    binding.recyclerView.isVisible = !state.isLoading
    adapter.submitList(state.items)
}
```

---

### XML-05: ViewModel binding (View UI only)

| ID | Rule |
|----|------|
| XML-05.1 | **MUST** ensure Fragment/Activity knows only the **ViewModel** – no repositories, use cases, or DAOs in the view layer. |
| XML-05.2 | **MUST** expose UI state from the ViewModel as **immutable** `UiState` data classes or sealed classes (`StateFlow`). |
| XML-05.3 | **MUST** invoke user actions as methods on the ViewModel (`viewModel.onXyzClicked()`), not put business logic in the Fragment. |
| XML-05.4 | **MUST** model one-time events (navigation, toast, snackbar) via `SharedFlow`/Channel/ sealed `UiEvent` and consume them **once** – **MUST NOT** navigate directly from the ViewModel using `Fragment` references. |
| XML-05.5 | **MUST NOT** scatter `textView.text = …` outside a central `render()`/`bind()` method; **SHOULD** have one place per screen that maps state to UI. |

```kotlin
// ✅ One-time event (example)
sealed interface ExampleUiEvent {
    data class NavigateToDetail(val id: Long) : ExampleUiEvent
    data class ShowMessage(val messageRes: Int) : ExampleUiEvent
}

// Fragment
viewLifecycleOwner.lifecycleScope.launch {
    viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
        viewModel.events.collect { event ->
            when (event) {
                is ExampleUiEvent.NavigateToDetail ->
                    findNavController().navigate(...)
                is ExampleUiEvent.ShowMessage ->
                    Snackbar.make(binding.root, event.messageRes, Snackbar.LENGTH_SHORT).show()
            }
        }
    }
}
```

---

### XML-06: RecyclerView and adapters

| ID | Rule |
|----|------|
| XML-06.1 | **MUST** use `AsyncListDiffer` + `DiffUtil.ItemCallback` (or `ListAdapter`) for dynamic lists. |
| XML-06.2 | **MUST** base `areItemsTheSame` on a stable ID (e.g. `recipeId`), **MUST NOT** compare only `position`. |
| XML-06.3 | **MUST** implement `areContentsTheSame` meaningfully (`==` for data classes or field comparison). |
| XML-06.4 | **MUST** use ViewHolders with **item ViewBinding** (`ItemXxxBinding`); **MUST NOT** use `findViewById` in the ViewHolder. |
| XML-06.5 | **MUST** inflate in `onCreateViewHolder` with `parent, false`. |
| XML-06.6 | **SHOULD** call `submitList(List)` on the main thread; for large lists prepare them in the ViewModel, do not filter/sort in `onBindViewHolder`. |
| XML-06.7 | **MUST NOT** use `notifyDataSetChanged()` for normal data updates (only exception: complete structural change without diff). |
| XML-06.8 | **SHOULD** set `recyclerView.itemAnimator = null` when animations cause flickering or performance suffers. |
| XML-06.9 | **MUST** set the `LayoutManager` once (e.g. in `onViewCreated`), not on every submit. |
| XML-06.10 | **SHOULD** use Coil/Glide with placeholder/error drawable for images in lists (see the performance chapter). |

```kotlin
// ✅ Required adapter pattern
class RecipeAdapter(
    private val onItemClick: (RecipeListItem) -> Unit,
) : RecyclerView.Adapter<RecipeAdapter.VH>() {

    private val diff = object : DiffUtil.ItemCallback<RecipeListItem>() {
        override fun areItemsTheSame(a: RecipeListItem, b: RecipeListItem) = a.id == b.id
        override fun areContentsTheSame(a: RecipeListItem, b: RecipeListItem) = a == b
    }
    private val differ = AsyncListDiffer(this, diff)

    fun submitItems(items: List<RecipeListItem>) = differ.submitList(items)

    inner class VH(private val binding: LstItemRecipeBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: RecipeListItem) {
            binding.textViewTitle.text = item.title
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
    // onCreateViewHolder / onBindViewHolder …
}
```

---

### XML-07: Navigation (View + Navigation Component)

| ID | Rule |
|----|------|
| XML-07.1 | **MUST** use the Jetpack Navigation Component with an XML `nav_graph` for new flows in View UI (see also the chapter [XML-07 Navigation](#xml-07-navigation-view--navigation-component)). |
| XML-07.2 | **MUST** use Safe Args for typed arguments where the graph defines arguments. |
| XML-07.3 | **MUST NOT** use manual `FragmentTransaction` for standard screen changes within an Activity without a compelling reason. |
| XML-07.4 | **MUST** use `findNavController()` from the Fragment view hierarchy; document deep links in the graph. |
| XML-07.5 | **SHOULD** couple bottom navigation / toolbar navigation via `AppBarConfiguration` and `NavController`. |

---

### XML-08: Dialogs, bottom sheets, snackbar

| ID | Rule |
|----|------|
| XML-08.1 | **SHOULD** use `MaterialAlertDialogBuilder` or the project's usual dialog base classes. |
| XML-08.2 | **MUST** give bottom sheets their own binding layout and `onDestroyView` cleanup as with Fragments. |
| XML-08.3 | **MUST** show a snackbar on `binding.root` or a Coordinator ancestor; text from `strings.xml`. |
| XML-08.4 | **MUST NOT** leave blocking custom dialogs without lifecycle awareness open across rotation. |

---

### XML-09: Themes, styles, and Material (XML)

| ID | Rule |
|----|------|
| XML-09.1 | **MUST** take app-wide colors/typography from `themes.xml` / `styles.xml` and Material theme attributes (`?attr/colorPrimary`). |
| XML-09.2 | **MUST NOT** duplicate hex colors in layouts when theme attributes exist. |
| XML-09.3 | **SHOULD** define reusable styles for recurring TextViews/Buttons (`TextAppearance`, `Widget.*`). |
| XML-09.4 | **MUST** account for dark mode (`values-night/`) if the app supports a night theme. |

---

### XML-10: Resources

| ID | Rule |
|----|------|
| XML-10.1 | **MUST** put new strings in `values/strings.xml` (and translations in `values-de/`, `values-es/` etc. if the feature is multilingual). |
| XML-10.2 | **MUST** use placeholders with `%1$s`, `%2$d` and `getString(R.string.x, arg)`. |
| XML-10.3 | **MUST** set `contentDescription` for informative `ImageView`/`ImageButton` or deliberately choose `importantForAccessibility="no"`. |
| XML-10.4 | **SHOULD** use vector drawables (`drawable/*.xml`) instead of PNG where possible. |
| XML-10.5 | **MUST NOT** duplicate sized bitmap assets for icons that can be represented as vectors. |

---

### XML-11: Accessibility (View)

| ID | Rule |
|----|------|
| XML-11.1 | **MUST** give clickable areas at least a **48dp** touch target (padding or `minHeight`/`minWidth`). |
| XML-11.2 | **MUST** use `android:labelFor` / meaningful labeling for custom controls. |
| XML-11.3 | **SHOULD** follow Material guidelines for contrast and font sizes; no states encoded by color alone without text/icon. |

---

### XML-12: Interoperability with Compose

| ID | Rule |
|----|------|
| XML-12.1 | **MUST** use `ComposeView` in Activity/Fragment when embedding Compose in XML and call `setContent { AppTheme { … } }`. |
| XML-12.2 | **MUST** ensure Compose content no longer references the bound view on `onDestroyView`/`onDispose`. |
| XML-12.3 | **SHOULD** keep state in the shared ViewModel; **MUST NOT** have parallel state sources in View and Compose without coordination. |

---

### XML-13: UI tests (Espresso, View UI)

| ID | Rule |
|----|------|
| XML-13.1 | **SHOULD** write instrumented tests with Espresso for critical View flows. |
| XML-13.2 | **MUST** use stable selectors (`testTag` in XML via `android:tag` or dedicated `test*` IDs only in `androidTest`). |
| XML-13.3 | **SHOULD** use `IdlingResource` or a synchronous test setup for async ViewModel updates. |

---

### XML-14: Code review checklist (View/XML)

- [ ] ViewBinding enabled, no `findViewById`
- [ ] `_binding = null` in `onDestroyView`
- [ ] `viewLifecycleOwner` + `repeatOnLifecycle(STARTED)` for Flows
- [ ] One central `render(state)` / clear state-to-UI mapping
- [ ] RecyclerView with DiffUtil/AsyncListDiffer
- [ ] Strings/dimens/theme attributes, no hardcoded UI texts
- [ ] ConstraintLayout flat, RecyclerView for long lists
- [ ] Navigation via nav graph / Safe Args
- [ ] No repository/use case calls in the Fragment
- [ ] Accessibility: contentDescription / touch target

---

### XML-15: Common anti-patterns (View)

| Anti-pattern | Why wrong | Instead |
|--------------|-----------|---------|
| Business logic in the Fragment | untestable, lifecycle | ViewModel + use case |
| `notifyDataSetChanged()` | no diff, jank | `submitList` + DiffUtil |
| Flow in `lifecycleScope` without repeatOnLifecycle | leaks / background updates | `viewLifecycleOwner` + `repeatOnLifecycle` |
| Binding the whole domain object to the adapter | unnecessary rebinds | UI model / DTO for the list |
| ScrollView + many items | memory/performance | RecyclerView |

---

