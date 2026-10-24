package rescue

data class RescueCase(
    val reference: String,
    val date: String,
    val location: String,
    val species: String,
    val count: Int,
    val condition: String,
    val assessment: String,
    val requiredCare: String,
    val status: String,
    val notes: String
) {
    fun summary() = "$reference  $date  $species x$count  $location  [$status]"
}

data class Animal(
    val name: String,
    val species: String,
    val condition: String,
    val care: String,
    val resources: String,
    val caseReference: String,
    val facility: String,
    val status: String,
    val skill: String
) {
    fun summary() = "$name ($species)  case $caseReference  facility ${facility.ifBlank { "none" }}  [$status]"
}

data class Facility(
    val name: String,
    val location: String,
    val capacity: Int,
    val suitableSpecies: String,
    val available: String
) {
    fun summary() = "$name  $location  holds $capacity  species: $suitableSpecies"
}

data class Equipment(
    val type: String,
    val quantity: Int,
    val location: String,
    val availability: String
) {
    fun summary() = "$type x$quantity  $location  [$availability]"
}

data class Staff(
    val name: String,
    val role: String,
    val skills: String,
    val availability: String
) {
    fun summary() = "$name  $role  skills: $skills  [$availability]"
}
