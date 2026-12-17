// CampusLocation.kt: The fixed list of campus locations a post can be tagged with.
package com.example.frankiefinder

import androidx.annotation.StringRes

/**
 * Every campus location a post can be tagged with.
 * Each entry points to its display name in strings.xml, so no location text is hardcoded.
 * @property nameRes (Int) string resource ID of the location's display name.
 */
enum class CampusLocation(@StringRes val nameRes: Int) {
    // Academic
    DOOLING(R.string.dooling),
    GAMBET(R.string.gambet),
    WILLS(R.string.wills),
    TREXLER(R.string.trexler),
    BRISSON(R.string.brisson),
    CAMPBELL(R.string.campbell),
    CHAPPUIS(R.string.chappuis),
    HURD(R.string.hurd),
    LABUDA(R.string.labuda),
    CRIME_SCENE_HOUSE(R.string.crime_scene_house),

    // Residence
    ANNECY(R.string.annecy),
    AVIAT(R.string.aviat),
    CONMY(R.string.conmy),
    DECHANTAL(R.string.dechantal),
    DONAHUE(R.string.donahue),
    FINNEGAN(R.string.finnegan),
    GUERIN(R.string.guerin),
    HARVEY(R.string.harvey),
    TOCIK(R.string.tocik),
    HEIGHTS(R.string.heights),

    // Student life & campus
    DUC(R.string.duc),
    DUC_FOOD_COURT(R.string.duc_food_court),
    OCONNOR(R.string.oconnor),
    CAMPUS_STORE(R.string.campus_store),
    DOROTHY_DAY(R.string.dorothy_day),
    CONNELLY_CHAPEL(R.string.connelly_chapel),
    WELCOME_CENTER(R.string.welcome_center),
    LAWLESS(R.string.lawless),
    BUCKLEY(R.string.buckley),
    DIJON(R.string.dijon),
    FROMENTIN(R.string.fromentin),
    TUCKER(R.string.tucker),
    ISENRING(R.string.isenring),
    JACQUIER(R.string.jacquier),
    FARM_HOUSE(R.string.farm_house),
    EOC(R.string.eoc),

    // Athletics & recreation
    BILLERA(R.string.billera),
    BASEBALL(R.string.baseball),
    SOFTBALL(R.string.softball),
    TENNIS(R.string.tennis),
    TRACK(R.string.track),
    TURF(R.string.turf),
    SOCCER_STADIUM(R.string.soccer_stadium),
    SOCCER_PRACTICE(R.string.soccer_practice),
    RUGBY(R.string.rugby),
    HEIGHTS_VOLLEYBALL(R.string.heights_volleyball),
    HEIGHTS_BASKETBALL(R.string.heights_basketball),
    HEIGHTS_HORSESHOE(R.string.heights_horseshoe),
    TOCIK_VOLLEYBALL(R.string.tocik_volleyball),
    TOCIK_BASKETBALL(R.string.tocik_basketball),
    TOCIK_HORSESHOE(R.string.tocik_horseshoe),
    BOCCE(R.string.bocce),
    DISC_GOLF(R.string.disc_golf);
}
