package com.example.capitallog.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.capitallog.R
import com.example.capitallog.presentation.preview.sampleTransactions
import com.example.capitallog.domain.model.Transaction
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.presentation.localization.AppLanguage
import com.example.capitallog.presentation.theme.CapitalLogTheme
import com.example.capitallog.presentation.theme.Spacing
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

// Верхняя панель: кнопка «назад» в круглой «таблетке», заголовок и действие справа.
@Composable
fun FinTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = Spacing.medium, vertical = Spacing.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.small),
    ) {
        if (onBack != null) {
            DarkPill(text = "‹", onClick = onBack, description = stringResource(R.string.back))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            DarkPill(text = actionLabel, onClick = onAction)
        }
    }
}

// Тёмная кнопка-«таблетка» (как кнопки меню и поиска в референсе).
@Composable
fun DarkPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Box(
        modifier = modifier
            .height(Spacing.pill)
            .defaultMinSize(minWidth = Spacing.pill)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .then(
                if (description != null) {
                    Modifier.semantics { contentDescription = description }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = Spacing.medium),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}

// Тёмная скруглённая панель для групп данных.
@Composable
fun Panel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Spacing.panel))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(Spacing.medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.small),
        content = content,
    )
}

// Переключатель языка EN | RU | KK.
@Composable
fun LanguageSwitcher(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.language_label)
    Row(
        modifier = modifier
            .height(Spacing.pill)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp)
            .semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AppLanguage.entries.forEach { language ->
            val isSelected = language == selected
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(language) },
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = language.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        }
    }
}

// Кнопка смены темы. В тёмной теме показывает солнце (нажми — станет светло),
// в светлой — луну (нажми — станет темно).
@Composable
fun ThemeToggle(
    isDark: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(
        if (isDark) R.string.theme_to_light else R.string.theme_to_dark,
    )
    val iconColor = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .size(Spacing.pill)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onToggle)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(20.dp)) {
            val side = size.minDimension
            val center = Offset(size.width / 2f, size.height / 2f)
            if (isDark) {
                // Солнце: круг и восемь лучей.
                drawCircle(iconColor, radius = side * 0.22f, center = center)
                repeat(8) { index ->
                    val angle = index * (Math.PI / 4).toFloat()
                    val inner = side * 0.36f
                    val outer = side * 0.48f
                    drawLine(
                        color = iconColor,
                        start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                        end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            } else {
                // Луна: большой круг минус смещённый круг.
                val moon = Path().apply { addOval(Rect(center, side * 0.42f)) }
                val cut = Path().apply {
                    addOval(Rect(Offset(center.x + side * 0.22f, center.y - side * 0.14f), side * 0.36f))
                }
                drawPath(Path.combine(PathOperation.Difference, moon, cut), iconColor)
            }
        }
    }
}

// Круг с символом: «−», «+», «%».
@Composable
fun CircleGlyph(glyph: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(28.dp)
            .border(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, style = MaterialTheme.typography.labelLarge)
    }
}

// Плитка быстрого действия: маленькая подпись + крупное название.
@Composable
fun ActionTile(
    smallLabel: String,
    title: String,
    glyph: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(Spacing.panel))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Spacing.medium),
    ) {
        CircleGlyph(glyph, Modifier.align(Alignment.TopEnd))
        Column(Modifier.align(Alignment.BottomStart)) {
            Text(
                smallLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, trailingText: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (trailingText != null) {
            Text(
                trailingText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Выбранный чип подсвечен акцентным цветом.
@Composable
fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainer,
            )
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Spacing.medium),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
        )
    }
}

@Composable
fun TransactionCard(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = transaction.amountColor()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(Spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(Spacing.pill)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = stringResource(R.string.cd_wallet_for, transactionTitle(transaction)),
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(accent),
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(Spacing.medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transactionTitle(transaction),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${categoryLabel(transaction.category)} · ${transaction.date}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(Spacing.small))
            Text(
                text = transaction.formattedAmount(),
                color = accent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun EmptyTransactions(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(Spacing.large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(R.drawable.ic_wallet),
            contentDescription = stringResource(R.string.cd_empty_wallet),
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(Spacing.touchTarget),
        )
        Spacer(Modifier.height(Spacing.small))
        Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
        Text(
            stringResource(R.string.empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// Название категории на языке интерфейса. Данные хранят ключ ("Food"), экран показывает перевод.
// Старые операции хранят название по умолчанию на разных языках — все они значат «новая операция».
private val defaultTitles = setOf("New transaction", "Новая операция", "Жаңа операция")

// Название операции на языке приложения: стандартное название переводится, своё — как есть.
@Composable
fun transactionTitle(transaction: Transaction): String =
    if (transaction.title.isBlank() || transaction.title in defaultTitles) {
        stringResource(R.string.new_transaction)
    } else {
        transaction.title
    }

@Composable
fun categoryLabel(category: String): String = when (category) {
    "All" -> stringResource(R.string.category_all)
    "Food" -> stringResource(R.string.category_food)
    "Transport" -> stringResource(R.string.category_transport)
    "Study" -> stringResource(R.string.category_study)
    "Housing" -> stringResource(R.string.category_housing)
    "Income" -> stringResource(R.string.category_income)
    "Salary" -> stringResource(R.string.category_salary)
    "Scholarship" -> stringResource(R.string.category_scholarship)
    "Freelance" -> stringResource(R.string.category_freelance)
    "Gift" -> stringResource(R.string.category_gift)
    "Other" -> stringResource(R.string.category_other)
    else -> category
}

@Composable
fun Transaction.formattedAmount(): String {
    val sign = if (type == TransactionType.Income) "+" else "−"
    return String.format(Locale.US, "%s$%,.2f", sign, amount)
}

@Composable
fun Transaction.amountColor(): Color =
    if (type == TransactionType.Income) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.error

@Preview(showBackground = true)
@Composable
private fun TransactionCardPreview() {
    CapitalLogTheme { TransactionCard(sampleTransactions.first(), {}) }
}

@Preview(showBackground = true)
@Composable
private fun CategoryChipPreview() {
    CapitalLogTheme { CategoryChip("Food", true, {}) }
}

@Preview(showBackground = true)
@Composable
private fun LanguageSwitcherPreview() {
    CapitalLogTheme { LanguageSwitcher(AppLanguage.Russian, {}) }
}

@Preview(showBackground = true)
@Composable
private fun ActionTilePreview() {
    CapitalLogTheme { ActionTile("Add", "Expense", "−", {}, Modifier.size(104.dp)) }
}

@Preview(showBackground = true)
@Composable
private fun EmptyTransactionsPreview() {
    CapitalLogTheme { EmptyTransactions() }
}

@Preview(showBackground = true)
@Composable
private fun FinTopBarPreview() {
    CapitalLogTheme { FinTopBar("Transaction details", onBack = {}) }
}
