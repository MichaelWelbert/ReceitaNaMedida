package br.com.receitanamedida.presentation.ui.measurement

import androidx.annotation.StringRes
import br.com.receitanamedida.R
import br.com.receitanamedida.domain.model.MeasurementProfileId

@StringRes
fun MeasurementProfileId.labelRes(): Int = when (this) {
    MeasurementProfileId.BR_METRIC -> R.string.profile_br_metric_label
    MeasurementProfileId.US_CUSTOMARY -> R.string.profile_us_customary_label
    MeasurementProfileId.CA_METRIC_MIXED -> R.string.profile_ca_metric_mixed_label
    MeasurementProfileId.UK_METRIC -> R.string.profile_uk_metric_label
    MeasurementProfileId.AU_METRIC -> R.string.profile_au_metric_label
    MeasurementProfileId.NZ_METRIC -> R.string.profile_nz_metric_label
    MeasurementProfileId.JP_METRIC -> R.string.profile_jp_metric_label
    MeasurementProfileId.METRIC_INTL -> R.string.profile_metric_intl_label
    MeasurementProfileId.IMPERIAL_LEGACY -> R.string.profile_imperial_legacy_label
}

@StringRes
fun MeasurementProfileId.descriptionRes(): Int = when (this) {
    MeasurementProfileId.BR_METRIC -> R.string.profile_br_metric_description_v2
    MeasurementProfileId.US_CUSTOMARY -> R.string.profile_us_customary_description
    MeasurementProfileId.CA_METRIC_MIXED -> R.string.profile_ca_metric_mixed_description
    MeasurementProfileId.UK_METRIC -> R.string.profile_uk_metric_description
    MeasurementProfileId.AU_METRIC -> R.string.profile_au_metric_description
    MeasurementProfileId.NZ_METRIC -> R.string.profile_nz_metric_description
    MeasurementProfileId.JP_METRIC -> R.string.profile_jp_metric_description
    MeasurementProfileId.METRIC_INTL -> R.string.profile_metric_intl_description
    MeasurementProfileId.IMPERIAL_LEGACY -> R.string.profile_imperial_legacy_description
}

@StringRes
fun MeasurementProfileId.exampleRes(): Int = when (this) {
    MeasurementProfileId.BR_METRIC -> R.string.profile_br_metric_example
    MeasurementProfileId.US_CUSTOMARY -> R.string.profile_us_customary_example
    MeasurementProfileId.CA_METRIC_MIXED -> R.string.profile_ca_metric_mixed_example
    MeasurementProfileId.UK_METRIC -> R.string.profile_uk_metric_example
    MeasurementProfileId.AU_METRIC -> R.string.profile_au_metric_example
    MeasurementProfileId.NZ_METRIC -> R.string.profile_nz_metric_example
    MeasurementProfileId.JP_METRIC -> R.string.profile_jp_metric_example
    MeasurementProfileId.METRIC_INTL -> R.string.profile_metric_intl_example
    MeasurementProfileId.IMPERIAL_LEGACY -> R.string.profile_imperial_legacy_example
}
