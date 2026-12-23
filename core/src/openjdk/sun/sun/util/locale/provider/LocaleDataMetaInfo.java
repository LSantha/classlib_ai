/*
 * Copyright (c) 2005, 2013, Oracle and/or its affiliates. All rights reserved.
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 * This code is free software; you can redistribute it and/or modify it
 * under the terms of the GNU General Public License version 2 only, as
 * published by the Free Software Foundation.  Oracle designates this
 * particular file as subject to the "Classpath" exception as provided
 * by Oracle in the LICENSE file that accompanied this code.
 */

package sun.util.locale.provider;

/**
 * @vm-specific JNode replacement for the OpenJDK build-generated
 * {@code LocaleDataMetaInfo}. The upstream class is produced by the JDK
 * build from the available resource bundles; in this classlib the locale
 * resources are fixed, so the list is generated here from the shipped
 * bundle suffixes.
 * <p>
 * A superset is returned for every base name: candidate-locale filtering
 * becomes a no-op (the bundles that exist are found by the normal lookup)
 * and the JRE provider adapter still gets a non-empty tag set, which both
 * of its consumers require.
 */
public final class LocaleDataMetaInfo {

    private static final String SUPPORTED = " ar ar_AE ar_BH ar_DZ ar_EG ar_IQ ar_JO ar_KW ar_LB ar_LY ar_MA ar_OM ar_QA ar_SA ar_SD ar_SY ar_TN ar_YE be be_BY bg bg_BG ca ca_ES cs cs_CZ da da_DK de de_AT de_CH de_DE de_LU el el_CY el_GR en en_AU en_CA en_GB en_IE en_IN en_MT en_NZ en_PH en_SG en_US en_ZA es es_AR es_BO es_CL es_CO es_CR es_DO es_EC es_ES es_GT es_HN es_MX es_NI es_PA es_PE es_PR es_PY es_SV es_US es_UY es_VE et et_EE fi fi_FI fr fr_BE fr_CA fr_CH fr_FR fr_LU ga ga_IE hi hi_IN hr hr_HR hu hu_HU in in_ID is is_IS it it_CH it_IT iw iw_IL ja ja_JP ja_JP_JP ko ko_KR lt lt_LT lv lv_LV mk mk_MK ms ms_MY mt mt_MT nl nl_BE nl_NL no no_NO no_NO_NY pl pl_PL pt pt_BR pt_PT ro ro_RO ru ru_RU sk sk_SK sl sl_SI sq sq_AL sr sr_BA sr_CS sr_ME sr_RS sv sv_SE th th_TH th_TH_TH tr tr_TR uk uk_UA vi vi_VN zh zh_CN zh_HK zh_SG zh_TW ";

    private LocaleDataMetaInfo() {
    }

    /**
     * @param baseName resource bundle base name (or "AvailableLocales")
     * @return the space-framed locale list
     */
    public static String getSupportedLocaleString(String baseName) {
        return SUPPORTED;
    }
}
