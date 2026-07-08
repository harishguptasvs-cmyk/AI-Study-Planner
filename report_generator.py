"""
AI Study Planner
Report Generator
"""

import pandas as pd


class ReportGenerator:

    @staticmethod
    def class_summary(df):

        subjects = [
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

        summary = {}

        summary["Total Students"] = len(df)

        summary["Average Attendance"] = round(
            df["Attendance"].mean(),
            2
        )

        summary["Overall Average"] = round(
            df[subjects].mean().mean(),
            2
        )

        summary["Highest Marks"] = int(
            df[subjects].max().max()
        )

        summary["Lowest Marks"] = int(
            df[subjects].min().min()
        )

        summary["Best Subject"] = (
            df[subjects].mean().idxmax()
        )

        summary["Weakest Subject"] = (
            df[subjects].mean().idxmin()
        )

        return summary

    @staticmethod
    def topper(df):

        subjects = [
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

        temp = df.copy()

        temp["Average"] = temp[subjects].mean(axis=1)

        topper = temp.sort_values(
            "Average",
            ascending=False
        ).iloc[0]

        return topper

    @staticmethod
    def weak_students(df):

        subjects = [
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

        temp = df.copy()

        temp["Average"] = temp[subjects].mean(axis=1)

        return temp[temp["Average"] < 50]

    @staticmethod
    def excellent_students(df):

        subjects = [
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

        temp = df.copy()

        temp["Average"] = temp[subjects].mean(axis=1)

        return temp[temp["Average"] >= 85]