package com.vpforex.app.ui.base

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vpforex.app.domain.BaseConverter
import com.vpforex.app.domain.NumberBase

@Composable
fun BaseConverterScreen(modifier: Modifier = Modifier) {
    val clipboard = LocalClipboardManager.current

    var dec by remember { mutableStateOf("") }
    var hex by remember { mutableStateOf("") }
    var bin by remember { mutableStateOf("") }
    var oct by remember { mutableStateOf("") }
    var errorBase by remember { mutableStateOf<NumberBase?>(null) }

    fun onValueChange(input: String, source: NumberBase) {
        if (input.isBlank()) {
            dec = ""; hex = ""; bin = ""; oct = ""
            errorBase = null
            return
        }
        val res = BaseConverter.convert(input, source)
        if (res.isError) {
            errorBase = source
            when (source) {
                NumberBase.DEC -> dec = input
                NumberBase.HEX -> hex = input
                NumberBase.BIN -> bin = input
                NumberBase.OCT -> oct = input
            }
        } else {
            errorBase = null
            dec = res.dec
            hex = res.hex
            bin = res.bin
            oct = res.oct
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "进制转换",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "支持任意精度大整数，在任意框输入即可实时同步",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        BaseInputCard(
            base = NumberBase.DEC,
            value = dec,
            isError = errorBase == NumberBase.DEC,
            onValueChange = { onValueChange(it, NumberBase.DEC) },
            onCopy = { if (dec.isNotEmpty()) clipboard.setText(AnnotatedString(dec)) }
        )
        BaseInputCard(
            base = NumberBase.HEX,
            value = hex,
            isError = errorBase == NumberBase.HEX,
            onValueChange = { onValueChange(it, NumberBase.HEX) },
            onCopy = { if (hex.isNotEmpty()) clipboard.setText(AnnotatedString(hex)) }
        )
        BaseInputCard(
            base = NumberBase.BIN,
            value = bin,
            isError = errorBase == NumberBase.BIN,
            onValueChange = { onValueChange(it, NumberBase.BIN) },
            onCopy = { if (bin.isNotEmpty()) clipboard.setText(AnnotatedString(bin)) }
        )
        BaseInputCard(
            base = NumberBase.OCT,
            value = oct,
            isError = errorBase == NumberBase.OCT,
            onValueChange = { onValueChange(it, NumberBase.OCT) },
            onCopy = { if (oct.isNotEmpty()) clipboard.setText(AnnotatedString(oct)) }
        )

        FilledTonalButton(
            onClick = {
                dec = ""; hex = ""; bin = ""; oct = ""
                errorBase = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("清空所有", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun BaseInputCard(
    base: NumberBase,
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = base.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = base.chineseName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "复制",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                isError = isError,
                placeholder = { Text("输入${base.chineseName}数字") },
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                ),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
