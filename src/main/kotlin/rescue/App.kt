package rescue

import java.awt.BorderLayout
import java.awt.GridLayout
import java.io.File
import javax.swing.DefaultListModel
import javax.swing.JButton
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JTabbedPane
import javax.swing.JTextField
import javax.swing.SwingUtilities

fun main() {
    SwingUtilities.invokeLater {
        val centre = RescueCentre(File("wildlife-rescue.txt"))
        centre.load()
        val frame = JFrame("Wildlife Rescue")
        frame.defaultCloseOperation = JFrame.EXIT_ON_CLOSE
        val tabs = JTabbedPane()
        tabs.addTab("Cases", casesTab(centre))
        tabs.addTab("Facilities", facilitiesTab(centre))
        tabs.addTab("Equipment", equipmentTab(centre))
        tabs.addTab("Staff", staffTab(centre))
        tabs.addTab("Animals", animalsTab(centre))
        frame.add(tabs)
        frame.setSize(860, 520)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }
}

private fun box() = JTextField(18)

private fun clear(vararg fields: JTextField) {
    for (field in fields) field.text = ""
}

private fun form(vararg rows: Pair<String, JTextField>): JPanel {
    val panel = JPanel(GridLayout(0, 2, 4, 4))
    for ((label, field) in rows) {
        panel.add(JLabel(label))
        panel.add(field)
    }
    return panel
}

private fun show(list: DefaultListModel<String>, lines: List<String>) {
    list.clear()
    for (line in lines) list.addElement(line)
}

private fun screen(form: JPanel, rows: JList<String>, addButton: JButton, deleteButton: JButton, matchButton: JButton? = null): JPanel {
    val buttons = JPanel()
    buttons.add(addButton)
    buttons.add(deleteButton)
    if (matchButton != null) buttons.add(matchButton)
    val panel = JPanel(BorderLayout(8, 8))
    panel.add(form, BorderLayout.WEST)
    panel.add(JScrollPane(rows), BorderLayout.CENTER)
    panel.add(buttons, BorderLayout.SOUTH)
    return panel
}

private fun casesTab(centre: RescueCentre): JPanel {
    val reference = box()
    val date = box()
    val location = box()
    val species = box()
    val count = box()
    val condition = box()
    val assessment = box()
    val requiredCare = box()
    val status = box()
    val notes = box()
    val lines = DefaultListModel<String>()
    val rows = JList(lines)
    val addButton = JButton("Add")
    val deleteButton = JButton("Delete selected")

    addButton.addActionListener {
        val howMany = count.text.trim().toIntOrNull()
        if (howMany == null || howMany < 1) {
            JOptionPane.showMessageDialog(addButton, "Count must be a whole number above 0.")
            return@addActionListener
        }
        val problem = centre.addCase(
            RescueCase(
                reference.text.trim(),
                date.text.trim(),
                location.text.trim(),
                species.text.trim(),
                howMany,
                condition.text.trim(),
                assessment.text.trim(),
                requiredCare.text.trim(),
                status.text.trim().ifBlank { "open" },
                notes.text.trim()
            )
        )
        if (problem != null) {
            JOptionPane.showMessageDialog(addButton, problem)
            return@addActionListener
        }
        clear(reference, date, location, species, count, condition, assessment, requiredCare, status, notes)
        show(lines, centre.cases.map { it.summary() })
    }

    deleteButton.addActionListener {
        val chosen = rows.selectedIndex
        if (chosen < 0) return@addActionListener
        val problem = centre.deleteCase(chosen)
        if (problem != null) {
            JOptionPane.showMessageDialog(deleteButton, problem)
            return@addActionListener
        }
        show(lines, centre.cases.map { it.summary() })
    }

    show(lines, centre.cases.map { it.summary() })
    return screen(
        form(
            "Reference" to reference,
            "Date" to date,
            "Location" to location,
            "Species" to species,
            "Count" to count,
            "Condition" to condition,
            "Assessment" to assessment,
            "Required care" to requiredCare,
            "Status" to status,
            "Notes" to notes
        ),
        rows,
        addButton,
        deleteButton
    )
}

private fun facilitiesTab(centre: RescueCentre): JPanel {
    val name = box()
    val location = box()
    val capacity = box()
    val suitableSpecies = box()
    val available = box()
    val lines = DefaultListModel<String>()
    val rows = JList(lines)
    val addButton = JButton("Add")
    val deleteButton = JButton("Delete selected")

    addButton.addActionListener {
        val howMany = capacity.text.trim().toIntOrNull()
        if (howMany == null || howMany < 1) {
            JOptionPane.showMessageDialog(addButton, "Capacity must be a whole number above 0.")
            return@addActionListener
        }
        val problem = centre.addFacility(
            Facility(name.text.trim(), location.text.trim(), howMany, suitableSpecies.text.trim(), available.text.trim())
        )
        if (problem != null) {
            JOptionPane.showMessageDialog(addButton, problem)
            return@addActionListener
        }
        clear(name, location, capacity, suitableSpecies, available)
        show(lines, centre.facilities.map { it.summary() })
    }

    deleteButton.addActionListener {
        val chosen = rows.selectedIndex
        if (chosen < 0) return@addActionListener
        val problem = centre.deleteFacility(chosen)
        if (problem != null) {
            JOptionPane.showMessageDialog(deleteButton, problem)
            return@addActionListener
        }
        show(lines, centre.facilities.map { it.summary() })
    }

    show(lines, centre.facilities.map { it.summary() })
    return screen(
        form(
            "Name" to name,
            "Location" to location,
            "Capacity" to capacity,
            "Suitable species" to suitableSpecies,
            "Available" to available
        ),
        rows,
        addButton,
        deleteButton
    )
}

private fun equipmentTab(centre: RescueCentre): JPanel {
    val type = box()
    val quantity = box()
    val location = box()
    val availability = box()
    val lines = DefaultListModel<String>()
    val rows = JList(lines)
    val addButton = JButton("Add")
    val deleteButton = JButton("Delete selected")

    addButton.addActionListener {
        val howMany = quantity.text.trim().toIntOrNull()
        if (howMany == null || howMany < 1) {
            JOptionPane.showMessageDialog(addButton, "Quantity must be a whole number above 0.")
            return@addActionListener
        }
        val writtenAvailability = availability.text.trim().ifBlank { "available" }
        val problem = centre.addEquipment(
            Equipment(type.text.trim(), howMany, location.text.trim(), writtenAvailability)
        )
        if (problem != null) {
            JOptionPane.showMessageDialog(addButton, problem)
            return@addActionListener
        }
        clear(type, quantity, location, availability)
        show(lines, centre.equipment.map { it.summary() })
    }

    deleteButton.addActionListener {
        val chosen = rows.selectedIndex
        if (chosen < 0) return@addActionListener
        centre.deleteEquipment(chosen)
        show(lines, centre.equipment.map { it.summary() })
    }

    show(lines, centre.equipment.map { it.summary() })
    return screen(
        form(
            "Type" to type,
            "Quantity" to quantity,
            "Location" to location,
            "Availability" to availability
        ),
        rows,
        addButton,
        deleteButton
    )
}

private fun staffTab(centre: RescueCentre): JPanel {
    val name = box()
    val role = box()
    val skills = box()
    val availability = box()
    val lines = DefaultListModel<String>()
    val rows = JList(lines)
    val addButton = JButton("Add")
    val deleteButton = JButton("Delete selected")

    addButton.addActionListener {
        val writtenAvailability = availability.text.trim().ifBlank { "available" }
        val problem = centre.addStaff(
            Staff(name.text.trim(), role.text.trim(), skills.text.trim(), writtenAvailability)
        )
        if (problem != null) {
            JOptionPane.showMessageDialog(addButton, problem)
            return@addActionListener
        }
        clear(name, role, skills, availability)
        show(lines, centre.staff.map { it.summary() })
    }

    deleteButton.addActionListener {
        val chosen = rows.selectedIndex
        if (chosen < 0) return@addActionListener
        centre.deleteStaff(chosen)
        show(lines, centre.staff.map { it.summary() })
    }

    show(lines, centre.staff.map { it.summary() })
    return screen(
        form(
            "Name" to name,
            "Role" to role,
            "Skills" to skills,
            "Availability" to availability
        ),
        rows,
        addButton,
        deleteButton
    )
}

private fun animalsTab(centre: RescueCentre): JPanel {
    val name = box()
    val species = box()
    val condition = box()
    val care = box()
    val resources = box()
    val skill = box()
    val caseReference = box()
    val facility = box()
    val status = box()
    val lines = DefaultListModel<String>()
    val rows = JList(lines)
    val addButton = JButton("Add")
    val deleteButton = JButton("Delete selected")
    val matchButton = JButton("Find matches")

    addButton.addActionListener {
        val problem = centre.addAnimal(
            Animal(
                name.text.trim(),
                species.text.trim(),
                condition.text.trim(),
                care.text.trim(),
                resources.text.trim(),
                caseReference.text.trim(),
                facility.text.trim(),
                status.text.trim().ifBlank { "in care" },
                skill.text.trim()
            )
        )
        if (problem != null) {
            JOptionPane.showMessageDialog(addButton, problem)
            return@addActionListener
        }
        clear(name, species, condition, care, resources, skill, caseReference, facility, status)
        show(lines, centre.animals.map { it.summary() })
    }

    matchButton.addActionListener {
        val wantedSpecies = species.text.trim()
        if (wantedSpecies.isBlank()) {
            JOptionPane.showMessageDialog(matchButton, "Species is required.")
            return@addActionListener
        }
        val places = centre.facilities.map { place ->
            val used = centre.animals.count { it.facility.equals(place.name, ignoreCase = true) }
            FacilityNeed(place.name, place.capacity - used, place.suitableSpecies)
        }
        val tools = centre.equipment.map { tool ->
            EquipmentNeed(tool.type, tool.quantity, tool.availability)
        }
        val people = centre.staff.map { person ->
            StaffNeed(person.name, person.skills, person.availability)
        }
        val found = Matcher.find(wantedSpecies, resources.text.trim(), skill.text.trim(), places, tools, people)
        if (found.isEmpty()) {
            JOptionPane.showMessageDialog(matchButton, "No matching resources.")
        } else {
            val text = found.joinToString("\n") { match ->
                "${match.facility()} + ${match.equipment()} + ${match.staff()}"
            }
            JOptionPane.showMessageDialog(matchButton, text)
        }
    }

    deleteButton.addActionListener {
        val chosen = rows.selectedIndex
        if (chosen < 0) return@addActionListener
        centre.deleteAnimal(chosen)
        show(lines, centre.animals.map { it.summary() })
    }

    show(lines, centre.animals.map { it.summary() })
    return screen(
        form(
            "Name" to name,
            "Species" to species,
            "Condition" to condition,
            "Care requirements" to care,
            "Resources" to resources,
            "Skill needed" to skill,
            "Case reference" to caseReference,
            "Facility" to facility,
            "Status" to status
        ),
        rows,
        addButton,
        deleteButton,
        matchButton
    )
}
