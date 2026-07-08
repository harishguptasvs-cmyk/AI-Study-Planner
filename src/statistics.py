"""
=========================================================
AI-Powered Personalized Study Plan Generator
Statistics Module
=========================================================
"""

import pandas as pd


class Statistics:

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
    def total_students(df: pd.DataFrame) -> int:
        return len(df)

    @staticmethod
    def average_marks(df: pd.DataFrame) -> float:
        return df[Statistics.SUBJECTS].mean().mean()

    @staticmethod
    def highest_marks(df: pd.DataFrame) -> int:
        return int(df[Statistics.SUBJECTS].max().max())

    @staticmethod
    def lowest_marks(df: pd.DataFrame) -> int:
        return int(df[Statistics.SUBJECTS].min().min())

    @staticmethod
    def average_attendance(df: pd.DataFrame) -> float:
        return df["Attendance"].mean()

    @staticmethod
    def subject_average(df: pd.DataFrame) -> pd.Series:
        return df[Statistics.SUBJECTS].mean()

    @staticmethod
    def strongest_subject(df: pd.DataFrame):
        avg = Statistics.subject_average(df)
        return avg.idxmax(), avg.max()

    @staticmethod
    def weakest_subject(df: pd.DataFrame):
        avg = Statistics.subject_average(df)
        return avg.idxmin(), avg.min()