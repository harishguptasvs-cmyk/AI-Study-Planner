"""
=========================================================
AI-Powered Personalized Study Plan Generator
Charts Module
=========================================================
"""

import pandas as pd
import plotly.express as px


class Charts:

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
    def subject_average_chart(df: pd.DataFrame):

        avg = df[Charts.SUBJECTS].mean()

        fig = px.bar(
            x=avg.index,
            y=avg.values,
            labels={
                "x": "Subjects",
                "y": "Average Marks"
            },
            title="📊 Subject Wise Average Marks"
        )

        fig.update_layout(height=450)

        return fig

    @staticmethod
    def attendance_chart(df: pd.DataFrame):

        attendance = df["Attendance"]

        present = (attendance >= 75).sum()
        low = (attendance < 75).sum()

        fig = px.pie(
            names=["Good Attendance", "Low Attendance"],
            values=[present, low],
            title="🥧 Attendance Distribution"
        )

        return fig

    @staticmethod
    def student_average_chart(df: pd.DataFrame):

        student_average = df[Charts.SUBJECTS].mean(axis=1)

        fig = px.bar(
            x=df["Name"],
            y=student_average,
            labels={
                "x": "Students",
                "y": "Average Marks"
            },
            title="📈 Student Average Performance"
        )

        fig.update_layout(height=450)

        return fig