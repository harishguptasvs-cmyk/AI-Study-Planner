"""
AI Study Planner Engine
"""

class StudyPlanner:

    SUBJECTS = [
        "Math",
        "Java",
        "Python",
        "DBMS",
        "OS",
        "CN",
        "DSA",
        "AI",
        "ML"
    ]

    @staticmethod
    def categorize_subjects(student):

        weak = []
        moderate = []
        strong = []

        for subject in StudyPlanner.SUBJECTS:

            marks = student[subject]

            if marks < 50:
                weak.append(subject)

            elif marks < 75:
                moderate.append(subject)

            else:
                strong.append(subject)

        return weak, moderate, strong

    @staticmethod
    def generate_plan(student):

        weak, moderate, strong = StudyPlanner.categorize_subjects(student)

        days = {
            "Monday": [],
            "Tuesday": [],
            "Wednesday": [],
            "Thursday": [],
            "Friday": [],
            "Saturday": [],
            "Sunday": []
        }

        days["Monday"] = weak[:2]
        days["Tuesday"] = weak[2:] + moderate[:1]
        days["Wednesday"] = moderate[1:3]
        days["Thursday"] = moderate[3:] + strong[:1]
        days["Friday"] = strong[1:3]
        days["Saturday"] = weak + moderate
        days["Sunday"] = strong

        return {
            "Weak": weak,
            "Moderate": moderate,
            "Strong": strong,
            "Schedule": days
        }