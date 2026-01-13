package com.rhyn.quizzy.client.dataset

import com.rhyn.quizzy.client.model.College
import com.rhyn.quizzy.client.model.Course

val msuTctoColleges = listOf(
    College(
        name = "College of Computer Studies",
        acronym = "CCS",
        courses = listOf(
            Course("Bachelor of Science in Information Technology", "BSIT"),
            Course("Bachelor of Science in Computer Applications", "BSCA")
        )
    ),
    College(
        name = "College of Fisheries",
        acronym = "COF",
        courses = listOf(
            Course(
                name = "Bachelor of Science in Fisheries",
                acronym = "BSF",
                majors = listOf("Aquaculture", "Fish Capture", "Fish Processing")
            ),
            Course("Bachelor of Science in Food Technology", "BSFT"),
            Course(
                name = "Diploma in Fisheries Technology",
                acronym = "DFT",
                majors = listOf("Aquaculture", "Fish Processing")
            )
        )
    ),
    College(
        name = "Institute of Oceanography and Environmental Science",
        acronym = "IOES",
        courses = listOf(
            Course("Bachelor of Science in Marine Biology", "BSMB"),
            Course("Bachelor of Science in Environmental Science", "BSES"),
            Course("Bachelor of Science in Marine Science", "BSMS")
        )
    ),
    College(
        name = "College of Arts and Sciences",
        acronym = "CAS",
        courses = listOf(
            Course("Bachelor of Arts in English Language Studies", "BAELS"),
            Course("Bachelor of Arts in Literary and Cultural Studies", "BALCS"),
            Course("Bachelor of Arts in History", "BAHist"),
            Course("Bachelor of Arts in Political Science", "BAPolSci"),
            Course("Bachelor of Science in Mathematics", "BSMath"),
            Course("Bachelor of Science in Statistics", "BSStat"),
            Course("Bachelor of Public Administration", "BPA"),
            Course("Bachelor of Science in Business Administration", "BSBA", listOf("Marketing"))
        )
    ),
    College(
        name = "College of Education",
        acronym = "COEd",
        courses = listOf(
            Course("Bachelor of Elementary Education", "BEEd"),
            Course("Bachelor of Early Childhood Education", "BECED"),
            Course(
                name = "Bachelor of Secondary Education",
                acronym = "BSEd",
                majors = listOf("English", "Mathematics", "Sciences", "Filipino", "Social Studies")
            ),
            Course("Bachelor of Physical Education", "BPEd")
        )
    ),
    College(
        name = "College of Islamic and Arabic Studies",
        acronym = "CIAS",
        courses = listOf(
            Course(
                name = "Bachelor of Arts in Islamic Studies",
                acronym = "BAIS",
                majors = listOf("Shari’ah", "Islamic History")
            ),
            Course("Bachelor of Science in Teaching Arabic", "BSTA")
        )
    ),
    College(
        name = "Graduate School",
        acronym = "GS",
        courses = listOf(
            Course("Master of Public Administration", "MPA"),
            Course(
                name = "Master of Arts in Education",
                acronym = "MAEd",
                majors = listOf("Educational Management", "Administration & Supervision")
            ),
            Course("Master of Arts in English Language Teaching", "MAELT"),
            Course("Master of Science in Teaching Mathematics", "MST-Math")
        )
    )
)