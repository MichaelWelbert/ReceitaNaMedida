package br.com.receitanamedida.core.share

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import br.com.receitanamedida.R
import br.com.receitanamedida.core.ai.model.AdaptedIngredientItem
import br.com.receitanamedida.core.ai.model.AdaptedRecipe
import java.io.File
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

internal suspend fun shareRecipeImage(
    activity: Activity,
    context: Context,
    recipe: AdaptedRecipe,
    targetLabel: String,
    scaleChipLabel: String?,
) {
    val locale = context.resources.configuration.locales[0]
    val labels = RecipeShareLabels(
        languageTag = locale.toLanguageTag(),
        titleFallback = context.getString(R.string.result_untitled_recipe),
        appName = context.getString(R.string.app_name),
        adaptedLabel = context.getString(R.string.result_share_adapted_label),
        ingredientsTitle = context.getString(R.string.result_ingredients_title),
        preparationTitle = context.getString(R.string.result_preparation_title),
        originalMeasureFormat = context.getString(R.string.result_original_measure),
        approximateLabel = context.getString(R.string.result_share_approx_label),
        noteText = context.getString(R.string.result_preparation_note),
        generatedByLabel = context.getString(R.string.result_share_generated_by),
        generatedDate = DateFormat.getDateInstance(DateFormat.LONG, locale).format(Date()),
        siteLabel = context.getString(R.string.result_share_site),
        targetLabel = targetLabel,
        ingredientCountLabel = context.getString(R.string.result_ingredient_count, recipe.groups.sumOf { it.items.size }),
        scaleChipLabel = scaleChipLabel,
    )
    val image = renderRecipeImage(context, recipe, labels)
    val file = try {
        withContext(Dispatchers.IO) {
            val directory = File(context.cacheDir, "shared_recipes").apply { mkdirs() }
            val expiredBefore = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
            directory.listFiles()?.filter { it.lastModified() < expiredBefore }?.forEach { it.delete() }
            val outputFile = File.createTempFile("recipe-", ".png", directory)
            try {
                outputFile.outputStream().use { output ->
                    check(image.compress(Bitmap.CompressFormat.PNG, 100, output))
                }
                outputFile
            } catch (error: Exception) {
                outputFile.delete()
                throw error
            }
        }
    } finally {
        image.recycle()
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        clipData = ClipData.newRawUri("recipe", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    activity.startActivity(Intent.createChooser(intent, context.getString(R.string.result_share_chooser_title)))
}

private suspend fun renderRecipeImage(
    context: Context,
    recipe: AdaptedRecipe,
    labels: RecipeShareLabels,
): Bitmap = withContext(Dispatchers.Default) {
    RecipeCanvasRenderer(context, recipe, labels).render()
}

private class RecipeCanvasRenderer(
    context: Context,
    private val recipe: AdaptedRecipe,
    private val labels: RecipeShareLabels,
) {
    private val locale = Locale.forLanguageTag(labels.languageTag)
    private val numberFormat = NumberFormat.getNumberInstance(locale).apply {
        maximumFractionDigits = 2
        isGroupingUsed = false
    }
    private val medium = context.typeface(R.font.poppins_medium, Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL))
    private val semibold = context.typeface(R.font.poppins_semibold, medium)
    private val bold = context.typeface(R.font.poppins_bold, Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD))
    private val extrabold = context.typeface(R.font.poppins_extrabold, bold)

    private val titlePaint = textPaint(40f, extrabold, Ink)
    private val brandPaint = textPaint(15f, extrabold, Ink)
    private val headerPaint = textPaint(11f, bold, White)
    private val sectionPaint = textPaint(16f, extrabold, Ink)
    private val chipPaint = textPaint(11.5f, bold, PrimaryInk)
    private val chipMutedPaint = textPaint(11.5f, bold, InkMuted)
    private val amountPaint = textPaint(15.5f, extrabold, PrimaryDeep)
    private val ingredientNamePaint = textPaint(13.5f, semibold, Ink)
    private val originalPaint = textPaint(10.5f, medium, Muted)
    private val tagPaint = textPaint(9.5f, bold, WarnInk)
    private val stepPaint = textPaint(13.5f, medium, InkSoft)
    private val stepNumberPaint = textPaint(12f, extrabold, PrimaryInk).apply { textAlign = Paint.Align.CENTER }
    private val notePaint = textPaint(11.5f, medium, WarnInk)
    private val footerPaint = textPaint(10f, semibold, Muted)

    fun render(): Bitmap {
        val width = 794f
        val left = 60f
        val right = 60f
        val bodyGap = 26f
        val ingredientWidth = 257f
        val preparationWidth = width - left - right - bodyGap - ingredientWidth
        val title = recipe.title?.takeIf { it.isNotBlank() } ?: labels.titleFallback
        val chips = listOfNotNull(labels.scaleChipLabel, labels.targetLabel, labels.ingredientCountLabel)

        val titleTop = 92f
        val titleHeight = measureText(title, width - left - right, titlePaint, 1.08f).toFloat()
        val chipsHeight = measureChips(chips, width - left - right)
        val bodyTop = titleTop + titleHeight + 19f + chipsHeight + 38f
        val ingredientHeight = measureIngredients(ingredientWidth)
        val preparationHeight = measurePreparation(preparationWidth)
        val footerTop = max(1045f, bodyTop + max(ingredientHeight, preparationHeight) + 38f)
        val imageHeight = ceil(footerTop + 52f).toInt()

        val maxPixels = min(36_000_000.0, Runtime.getRuntime().maxMemory() / 12.0)
        val scale = min(2.4, sqrt(maxPixels / (width * imageHeight))).coerceAtLeast(1.0)
        val bitmap = Bitmap.createBitmap(ceil(width * scale).toInt(), ceil(imageHeight * scale).toInt(), Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap).apply { scale(scale.toFloat(), scale.toFloat()) }

        canvas.drawColor(App)
        drawBlob(canvas, width)
        drawBrand(canvas, left, 53f, width - right)
        drawTitle(canvas, title, chips, left, titleTop, width - left - right)
        drawIngredients(canvas, left, bodyTop, ingredientWidth)
        drawPreparation(canvas, left + ingredientWidth + bodyGap, bodyTop, preparationWidth)
        drawFooter(canvas, left, footerTop, width - left - right)
        return bitmap
    }

    private fun drawBlob(canvas: Canvas, width: Float) {
        val path = Path().apply {
            moveTo(width - 176f, 0f)
            lineTo(width, 0f)
            lineTo(width, 108f)
            cubicTo(width - 8f, 130f, width - 35f, 136f, width - 70f, 136f)
            lineTo(width - 118f, 136f)
            cubicTo(width - 158f, 136f, width - 176f, 112f, width - 176f, 0f)
            close()
        }
        canvas.drawPath(path, fill(Primary))
    }

    private fun drawBrand(canvas: Canvas, x: Float, y: Float, maxX: Float) {
        canvas.drawRoundRect(RectF(x, y, x + 34f, y + 34f), 11f, 11f, fill(Primary))
        val drop = Path().apply {
            moveTo(x + 17f, y + 8f)
            cubicTo(x + 24f, y + 17f, x + 28f, y + 22f, x + 28f, y + 26f)
            cubicTo(x + 28f, y + 33f, x + 6f, y + 33f, x + 6f, y + 26f)
            cubicTo(x + 6f, y + 22f, x + 10f, y + 17f, x + 17f, y + 8f)
            close()
        }
        canvas.drawPath(drop, fill(White))
        canvas.drawText(labels.appName, x + 46f, y + 23f, brandPaint)
        val headerWidth = headerPaint.measureText(labels.adaptedLabel)
        canvas.drawText(labels.adaptedLabel, maxX - headerWidth, y + 23f, headerPaint)
    }

    private fun drawTitle(canvas: Canvas, title: String, chips: List<String>, x: Float, y: Float, width: Float) {
        drawStaticText(canvas, title, x, y, width, titlePaint, 1.08f)
        drawChips(canvas, chips, x, y + measureText(title, width, titlePaint, 1.08f) + 20f, width)
    }

    private fun drawIngredients(canvas: Canvas, x: Float, y: Float, width: Float) {
        drawSectionTitle(canvas, labels.ingredientsTitle, x, y)
        val boxTop = y + 38f
        val boxHeight = measureIngredients(width) - 38f
        canvas.drawRoundRect(RectF(x, boxTop, x + width, boxTop + boxHeight), 19f, 19f, fill(Card))
        canvas.drawRoundRect(RectF(x, boxTop, x + width, boxTop + boxHeight), 19f, 19f, stroke(Line, 1.4f))
        var cursor = boxTop + 12f
        recipe.groups.forEach { group ->
            if (recipe.groups.size > 1 && group.name.isNotBlank()) {
                drawStaticText(canvas, group.name, x + 19f, cursor, width - 38f, originalPaint)
                cursor += measureText(group.name, width - 38f, originalPaint) + 8f
            }
            group.items.forEach { item ->
                cursor = drawIngredient(canvas, item, x + 19f, cursor, width - 38f)
                val isLast = group == recipe.groups.last() && item == group.items.last()
                if (!isLast) {
                    canvas.drawRect(x + 19f, cursor + 4f, x + width - 19f, cursor + 5.2f, fill(Line))
                    cursor += 15f
                }
            }
        }
    }

    private fun drawIngredient(canvas: Canvas, item: AdaptedIngredientItem, x: Float, y: Float, width: Float): Float {
        var cursor = y
        item.shareAmount(numberFormat)?.let {
            drawStaticText(canvas, it, x, cursor, width, amountPaint)
            cursor += measureText(it, width, amountPaint) + 4f
        }
        drawStaticText(canvas, item.name, x, cursor, width, ingredientNamePaint)
        cursor += measureText(item.name, width, ingredientNamePaint) + 5f
        if (item.originalText.isNotBlank()) {
            val original = String.format(locale, labels.originalMeasureFormat, item.originalText)
            drawStaticText(canvas, original, x, cursor, width, originalPaint)
            cursor += measureText(original, width, originalPaint) + 6f
        }
        if (item.approximate) {
            val tagWidth = tagPaint.measureText(labels.approximateLabel) + 16f
            canvas.drawRoundRect(RectF(x, cursor, x + tagWidth, cursor + 18f), 7f, 7f, fill(WarnBg))
            canvas.drawRoundRect(RectF(x, cursor, x + tagWidth, cursor + 18f), 7f, 7f, stroke(WarnBorder, 1f))
            canvas.drawText(labels.approximateLabel, x + 8f, cursor + 13f, tagPaint)
            cursor += 23f
        }
        return cursor + 8f
    }

    private fun drawPreparation(canvas: Canvas, x: Float, y: Float, width: Float) {
        val steps = recipe.preparation?.adaptedText.orEmpty().recipeSteps()
        if (steps.isEmpty()) return
        drawSectionTitle(canvas, labels.preparationTitle, x, y)
        var cursor = y + 38f
        steps.forEachIndexed { index, step ->
            val text = step.cleanMarkdown()
            val stepHeight = measureText(text, width - 42f, stepPaint, 1.6f)
            canvas.drawCircle(x + 14f, cursor + 14f, 13f, fill(Tint))
            canvas.drawText((index + 1).toString(), x + 14f, cursor + 18f, stepNumberPaint)
            drawStaticText(canvas, text, x + 36f, cursor, width - 36f, stepPaint, 1.6f)
            cursor += stepHeight + 16f
            if (index < steps.lastIndex) {
                canvas.drawRect(x, cursor - 3f, x + width, cursor - 1.8f, fill(Line))
            }
        }
        val noteHeight = measureText(labels.noteText, width - 50f, notePaint, 1.5f) + 30f
        cursor += 13f
        canvas.drawRoundRect(RectF(x, cursor, x + width, cursor + noteHeight), 15f, 15f, fill(WarnBg))
        canvas.drawRoundRect(RectF(x, cursor, x + width, cursor + noteHeight), 15f, 15f, stroke(WarnBorder, 1.4f))
        canvas.drawCircle(x + 18f, cursor + 20f, 8f, stroke(WarnInk, 1.8f))
        stepNumberPaint.color = WarnInk
        canvas.drawText("!", x + 18f, cursor + 24f, stepNumberPaint)
        stepNumberPaint.color = PrimaryInk
        drawStaticText(canvas, labels.noteText, x + 36f, cursor + 12f, width - 50f, notePaint, 1.5f)
    }

    private fun drawFooter(canvas: Canvas, x: Float, y: Float, width: Float) {
        canvas.drawRect(x, y, x + width, y + 1.5f, fill(Line))
        val top = y + 16f
        canvas.drawRoundRect(RectF(x, top, x + 23f, top + 23f), 7f, 7f, fill(Tile))
        canvas.drawText("${labels.generatedByLabel} ${labels.appName}", x + 32f, top + 16f, footerPaint)
        val right = "${labels.generatedDate} · ${labels.siteLabel}"
        canvas.drawText(right, x + width - footerPaint.measureText(right), top + 16f, footerPaint)
    }

    private fun drawSectionTitle(canvas: Canvas, title: String, x: Float, y: Float) {
        canvas.drawText(title, x, y + 16f, sectionPaint)
        canvas.drawRoundRect(RectF(x, y + 25f, x + 46f, y + 30f), 3f, 3f, fill(Primary))
    }

    private fun measureIngredients(width: Float): Float {
        var height = 38f + 24f
        recipe.groups.forEach { group ->
            if (recipe.groups.size > 1 && group.name.isNotBlank()) {
                height += measureText(group.name, width - 38f, originalPaint) + 8f
            }
            group.items.forEachIndexed { index, item ->
                height += measureIngredient(item, width - 38f)
                if (index < group.items.lastIndex || group != recipe.groups.last()) height += 15f
            }
        }
        return height + 12f
    }

    private fun measureIngredient(item: AdaptedIngredientItem, width: Float): Float {
        var height = 8f
        item.shareAmount(numberFormat)?.let { height += measureText(it, width, amountPaint) + 4f }
        height += measureText(item.name, width, ingredientNamePaint) + 5f
        if (item.originalText.isNotBlank()) {
            val original = String.format(locale, labels.originalMeasureFormat, item.originalText)
            height += measureText(original, width, originalPaint) + 6f
        }
        if (item.approximate) height += 23f
        return height + 8f
    }

    private fun measurePreparation(width: Float): Float {
        val steps = recipe.preparation?.adaptedText.orEmpty().recipeSteps()
        if (steps.isEmpty()) return 0f
        val stepsHeight = steps.sumOf { (measureText(it.cleanMarkdown(), width - 42f, stepPaint, 1.6f) + 16f).toDouble() }.toFloat()
        val noteHeight = measureText(labels.noteText, width - 50f, notePaint, 1.5f) + 43f
        return 38f + stepsHeight + noteHeight
    }

    private fun measureChips(chips: List<String>, width: Float): Float {
        var x = 0f
        var rows = 1
        chips.forEach { chip ->
            val chipWidth = min(width, chipPaint.measureText(chip) + 30f)
            if (x > 0f && x + chipWidth > width) {
                rows += 1
                x = 0f
            }
            x += chipWidth + 10f
        }
        return rows * 26f + (rows - 1) * 8f
    }

    private fun drawChips(canvas: Canvas, chips: List<String>, x: Float, y: Float, width: Float) {
        var cursorX = x
        var cursorY = y
        chips.forEachIndexed { index, chip ->
            val paint = if (index == chips.lastIndex) chipMutedPaint else chipPaint
            val bg = if (index == chips.lastIndex) Surface else Tint
            val chipWidth = min(width, paint.measureText(chip) + 30f)
            if (cursorX > x && cursorX + chipWidth > x + width) {
                cursorX = x
                cursorY += 34f
            }
            canvas.drawRoundRect(RectF(cursorX, cursorY, cursorX + chipWidth, cursorY + 26f), 13f, 13f, fill(bg))
            drawStaticText(canvas, chip, cursorX + 15f, cursorY + 7f, chipWidth - 30f, paint)
            cursorX += chipWidth + 10f
        }
    }
}

private fun Context.typeface(fontRes: Int, fallback: Typeface): Typeface =
    ResourcesCompat.getFont(this, fontRes) ?: fallback

private fun textPaint(size: Float, typeface: Typeface, color: Int): TextPaint =
    TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        this.typeface = typeface
        this.color = color
    }

private fun fill(color: Int): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

private fun stroke(color: Int, width: Float): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        this.color = color
    }

private fun measureText(
    text: String,
    width: Float,
    paint: TextPaint,
    lineSpacingMultiplier: Float = 1.0f,
): Int =
    staticLayout(text, width, paint, lineSpacingMultiplier).height

private fun drawStaticText(
    canvas: Canvas,
    text: String,
    x: Float,
    y: Float,
    width: Float,
    paint: TextPaint,
    lineSpacingMultiplier: Float = 1.0f,
) {
    canvas.save()
    canvas.translate(x, y)
    staticLayout(text, width, paint, lineSpacingMultiplier).draw(canvas)
    canvas.restore()
}

private fun staticLayout(
    text: String,
    width: Float,
    paint: TextPaint,
    lineSpacingMultiplier: Float,
): StaticLayout =
    StaticLayout.Builder.obtain(text, 0, text.length, paint, max(1, width.toInt()))
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setLineSpacing(0f, lineSpacingMultiplier)
        .setIncludePad(false)
        .build()

private fun AdaptedIngredientItem.shareAmount(format: NumberFormat): String? {
    val quantity = convertedQuantity ?: normalizedQuantity ?: return null
    val unit = if (convertedQuantity != null) convertedUnit else normalizedUnit
    return buildString {
        if (approximate) append("~")
        append(format.format(quantity))
        unit?.takeIf { it.isNotBlank() }?.let { append(" $it") }
    }
}

private fun String.recipeSteps(): List<String> {
    val text = trim()
        .replace("\r\n", "\n")
        .replace("\r", "\n")
        .replace(Regex("\\s+(?=\\d+[.)]\\s+)"), "\n")

    val lineSteps = text.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .map { it.replace(Regex("^(?:\\d+[.)]|[-*])\\s+"), "") }
        .toList()
    if (lineSteps.size > 1) return lineSteps

    return lineSteps
        .flatMap { step ->
            step.split(Regex("(?<=[.!?])\\s+(?=[A-ZÀ-ÖØ-Ý0-9])"))
        }
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

private fun String.cleanMarkdown(): String =
    replace("**", "")

private const val Primary = 0xFFD9542B.toInt()
private const val PrimaryDeep = 0xFFB8421E.toInt()
private const val PrimaryInk = 0xFF8F3316.toInt()
private const val Tint = 0xFFFCE7DD.toInt()
private const val Tile = 0xFFFBD9C8.toInt()
private const val App = 0xFFFFFAF4.toInt()
private const val Card = 0xFFFFFFFF.toInt()
private const val Surface = 0xFFF4EEE9.toInt()
private const val Line = 0xFFEFE7E1.toInt()
private const val Ink = 0xFF181310.toInt()
private const val InkSoft = 0xFF3B322C.toInt()
private const val InkMuted = 0xFF6A5B52.toInt()
private const val Muted = 0xFF9A8A80.toInt()
private const val WarnBg = 0xFFFDF3E6.toInt()
private const val WarnBorder = 0xFFF0DCC0.toInt()
private const val WarnInk = 0xFF8A5A18.toInt()
private const val White = 0xFFFFFFFF.toInt()
