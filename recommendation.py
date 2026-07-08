"""
AI Study Planner
Recommendation Engine
"""

class Recommendation:

    @staticmethod
    def tips(profile):

        if "High Performer" in profile:

            return [
                "Maintain your current performance.",
                "Solve advanced problems daily.",
                "Revise every weekend.",
                "Help classmates to reinforce concepts."
            ]

        if "Consistent" in profile:

            return [
                "Revise weak topics every day.",
                "Practice one coding problem daily.",
                "Take one mock test every week.",
                "Focus on accuracy."
            ]

        return [
            "Study at least 2 hours daily.",
            "Complete weak subjects first.",
            "Practice previous year questions.",
            "Revise before sleeping.",
            "Take a mock test every Sunday."
        ]

    @staticmethod
    def daily_hours(profile):

        if "High Performer" in profile:
            return 2

        if "Consistent" in profile:
            return 3

        return 4