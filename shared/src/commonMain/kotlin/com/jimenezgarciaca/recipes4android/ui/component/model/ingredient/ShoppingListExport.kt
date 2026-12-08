package com.jimenezgarciaca.recipes4android.ui.component.model.ingredient

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorIngredient
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.ingredients_send_to_shopping
import com.jimenezgarciaca.recipes4android.shareTextHandler
import org.jetbrains.compose.resources.stringResource
import kotlin.math.ceil
import kotlin.math.round

/**
 * Unidades con las que tiene sentido comprar. Con cualquier otra (cucharadas, tazas,
 * dientes, pizcas...) se apunta solo el producto, sin cantidad.
 */
private val PURCHASE_UNITS = setOf(
    "g", "g.", "gr", "gr.", "gramo", "gramos",
    "kg", "kg.", "kilo", "kilos", "kilogramo", "kilogramos",
    "ml", "cl", "l", "litro", "litros",
    "lata", "latas", "bote", "botes", "tarro", "tarros",
    "paquete", "paquetes", "sobre", "sobres", "bolsa", "bolsas",
    "botella", "botellas", "brick", "bricks", "barra", "barras",
    "tableta", "tabletas", "docena", "docenas", "unidad", "unidades",
    "pieza", "piezas"
)

/**
 * Mensaje para el bot de la compra (matrix-grocy-bot): "+ producto, producto, ...".
 *
 * Deja fuera los encabezados, los ingredientes marcados (lo que ya hay en casa) y los
 * alimentos que Tandoor tiene marcados para no ir a la lista de la compra. Las
 * cantidades se ajustan a las raciones elegidas. Devuelve null si no queda nada.
 */
fun List<TandoorIngredient>.toShoppingBotMessage(scale: Double): String? {
    val items = mapNotNull { it.toShoppingItem(scale) }.distinct()
    if(items.isEmpty()) return null

    return "+ " + items.joinToString(", ")
}

private fun TandoorIngredient.toShoppingItem(scale: Double): String? {
    if(is_header || tickedOff) return null
    val food = food ?: return null
    if(food.ignore_shopping) return null

    val scaledAmount = amount * scale
    val unitName = unit?.name?.trim()?.lowercase()
    val amountText = if(!no_amount && scaledAmount > 0.0 && (unit == null || unitName in PURCHASE_UNITS))
        scaledAmount.toShoppingAmount(countable = unit == null)
    else
        null

    val text = if(amountText != null) {
        listOfNotNull(
            amountText,
            unit?.let { getUnitLabel(scaledAmount) },
            getLabel(scaledAmount)
        ).joinToString(" ")
    } else {
        food.name
    }

    // la coma separa productos en el mensaje del bot
    return text.replace(',', ' ').replace(Regex("\\s+"), " ").trim().ifBlank { null }
}

/**
 * Cantidad con punto decimal (la coma separaría productos). Lo que se cuenta por
 * unidades se redondea hacia arriba: media cebolla se compra como una.
 */
private fun Double.toShoppingAmount(countable: Boolean): String? {
    val value = when {
        countable -> ceil(this)
        this >= 10 -> round(this)
        else -> round(this * 10) / 10
    }
    if(value <= 0.0) return null

    return if(value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}

/**
 * Botón que abre el menú Compartir con la lista para el bot de la compra.
 */
@Composable
fun SendToShoppingButton(
    modifier: Modifier = Modifier,
    ingredients: List<TandoorIngredient>,
    scale: Double
) {
    val shareText = shareTextHandler()
    val message = ingredients.toShoppingBotMessage(scale)

    FilledTonalButton(
        modifier = modifier,
        enabled = message != null,
        onClick = { message?.let(shareText) },
        contentPadding = ButtonDefaults.ButtonWithIconContentPadding
    ) {
        Icon(
            imageVector = Icons.Rounded.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(ButtonDefaults.IconSize)
        )
        Spacer(Modifier.width(ButtonDefaults.IconSpacing))
        Text(stringResource(Res.string.ingredients_send_to_shopping))
    }
}
