"""
=========================================================
AI-Powered Personalized Study Plan Generator
Validator Module
=========================================================
"""

import pandas as pd

from src.config import AppConfig


class DataValidator:
    """
    Performs validation on uploaded datasets.
    """

    @staticmethod
    def validate(df: pd.DataFrame) -> tuple[bool, list]:
        """
        Validate the dataset.

        Returns
        -------
        (is_valid, errors)
        """

        errors = []

        # ----------------------------
        # Empty Dataset
        # ----------------------------
        if df.empty:
            errors.append("Dataset is empty.")

        # ----------------------------
        # Required Columns
        # ----------------------------
        missing_columns = [
            col
            for col in AppConfig.REQUIRED_COLUMNS
            if col not in df.columns
        ]

        if missing_columns:
            errors.append(
                f"Missing Columns: {', '.join(missing_columns)}"
            )

        # ----------------------------
        # Duplicate Student IDs
        # ----------------------------
        if "Student_ID" in df.columns:

            if df["Student_ID"].duplicated().any():
                errors.append("Duplicate Student_ID values found.")

        # ----------------------------
        # Missing Values
        # ----------------------------
        if df.isnull().sum().sum() > 0:
            errors.append("Dataset contains missing values.")

        # ----------------------------
        # Marks Validation
        # ----------------------------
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

        for subject in subjects:

            if subject in df.columns:

                invalid = (
                    (df[subject] < 0) |
                    (df[subject] > 100)
                )

                if invalid.any():
                    errors.append(
                        f"Invalid marks found in {subject}."
                    )

        # ----------------------------
        # Attendance Validation
        # ----------------------------
        if "Attendance" in df.columns:

            invalid = (
                (df["Attendance"] < 0) |
                (df["Attendance"] > 100)
            )

            if invalid.any():
                errors.append(
                    "Attendance should be between 0 and 100."
                )

        return len(errors) == 0, errors