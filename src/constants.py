"""
=========================================================
AI-Powered Personalized Study Plan Generator
Constants Module

Author  : Harish Gupta
Version : 1.0.0

This module stores all reusable constants
used throughout the application.
=========================================================
"""


class Messages:
    """
    Success, Error and Information Messages.
    """

    # -----------------------------
    # Success Messages
    # -----------------------------
    DATA_UPLOADED = "Dataset uploaded successfully."
    DATA_SAVED = "Dataset saved successfully."
    VALIDATION_SUCCESS = "Dataset validation completed successfully."
    STUDENT_ADDED = "Student record added successfully."

    # -----------------------------
    # Error Messages
    # -----------------------------
    INVALID_FILE = "Only CSV files are allowed."
    EMPTY_DATASET = "The uploaded dataset is empty."
    MISSING_COLUMNS = "Required columns are missing."
    DUPLICATE_IDS = "Duplicate Student IDs found."
    INVALID_MARKS = "Marks must be between 0 and 100."
    INVALID_ATTENDANCE = "Attendance must be between 0 and 100."
    FILE_NOT_FOUND = "Dataset file not found."

    # -----------------------------
    # General Messages
    # -----------------------------
    LOADING = "Loading..."
    PROCESSING = "Processing..."
    READY = "Application Ready"


class Subjects:
    """
    Subject Names
    """

    MATH = "Math"
    JAVA = "Java"
    PYTHON = "Python"
    DBMS = "DBMS"
    OS = "OS"
    CN = "CN"
    DSA = "DSA"
    AI = "AI"
    ML = "ML"

    ALL = [
        MATH,
        JAVA,
        PYTHON,
        DBMS,
        OS,
        CN,
        DSA,
        AI,
        ML
    ]


class Icons:
    """
    Icons used throughout the application.
    """

    HOME = "🏠"
    UPLOAD = "📁"
    DASHBOARD = "📊"
    STUDENT = "🎓"
    ABOUT = "ℹ️"
    SUCCESS = "✅"
    ERROR = "❌"
    WARNING = "⚠️"
    INFO = "💡"
    BOOK = "📚"
    DOWNLOAD = "⬇️"
    UPLOAD_ICON = "⬆️"
    CHART = "📈"
    REPORT = "📄"


class FileNames:
    """
    Standard filenames used in the project.
    """

    SAMPLE_DATASET = "sample_student_scores.csv"
    MANUAL_DATASET = "manual_input.csv"
    STUDY_PLAN = "study_plan.pdf"
    EXCEL_EXPORT = "study_plan.xlsx"


class Theme:
    """
    Theme Colors
    """

    PRIMARY = "#2563EB"
    SECONDARY = "#22C55E"
    SUCCESS = "#16A34A"
    WARNING = "#F59E0B"
    ERROR = "#DC2626"
    BACKGROUND = "#F8FAFC"
    CARD = "#FFFFFF"
    TEXT = "#1E293B"


class AppInfo:
    """
    Application Information
    """

    NAME = "AI-Powered Personalized Study Plan Generator"
    VERSION = "1.0.0"
    AUTHOR = "Harish Gupta"