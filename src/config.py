"""
=========================================================
AI-Powered Personalized Study Plan Generator
Configuration Module

Author  : Harish Gupta
Version : 1.0.0

This module stores all project configurations,
folder paths, theme colors and helper methods.
=========================================================
"""

from pathlib import Path


class AppConfig:
    """
    Central configuration class for the application.
    """

    # --------------------------------------------------
    # Project Information
    # --------------------------------------------------
    APP_NAME = "AI-Powered Personalized Study Plan Generator"
    VERSION = "1.0.0"
    AUTHOR = "Harish Gupta"

    # --------------------------------------------------
    # Root Directory
    # --------------------------------------------------
    BASE_DIR = Path(__file__).resolve().parent.parent

    # --------------------------------------------------
    # Folder Paths
    # --------------------------------------------------
    ASSETS_DIR = BASE_DIR / "assets"
    DATA_DIR = BASE_DIR / "data"
    UPLOAD_DIR = DATA_DIR / "uploads"

    MODEL_DIR = BASE_DIR / "models"
    REPORT_DIR = BASE_DIR / "reports"
    EXPORT_DIR = BASE_DIR / "exports"

    PAGES_DIR = BASE_DIR / "pages"

    # --------------------------------------------------
    # Dataset
    # --------------------------------------------------
    SAMPLE_DATASET = DATA_DIR / "sample_student_scores.csv"

    # --------------------------------------------------
    # Theme
    # --------------------------------------------------
    PRIMARY_COLOR = "#2563EB"
    SECONDARY_COLOR = "#22C55E"
    BACKGROUND_COLOR = "#F8FAFC"
    TEXT_COLOR = "#1E293B"

    # --------------------------------------------------
    # File Settings
    # --------------------------------------------------
    MAX_UPLOAD_SIZE_MB = 50

    ALLOWED_EXTENSIONS = [
        ".csv"
    ]

    # --------------------------------------------------
    # Required Dataset Columns
    # --------------------------------------------------
    REQUIRED_COLUMNS = [
        "Student_ID",
        "Name",
        "Math",
        "Java",
        "Python",
        "DBMS",
        "OS",
        "CN",
        "DSA",
        "AI",
        "ML",
        "Attendance"
    ]

    # --------------------------------------------------
    # Marks Constraints
    # --------------------------------------------------
    MIN_MARK = 0
    MAX_MARK = 100

    MIN_ATTENDANCE = 0
    MAX_ATTENDANCE = 100

    # --------------------------------------------------
    # Dashboard
    # --------------------------------------------------
    DEFAULT_PAGE_TITLE = APP_NAME
    PAGE_ICON = "📚"

    LAYOUT = "wide"


def create_project_directories() -> None:
    """
    Creates all required project folders
    if they do not already exist.
    """

    directories = [

        AppConfig.ASSETS_DIR,
        AppConfig.DATA_DIR,
        AppConfig.UPLOAD_DIR,
        AppConfig.MODEL_DIR,
        AppConfig.REPORT_DIR,
        AppConfig.EXPORT_DIR

    ]

    for directory in directories:
        directory.mkdir(parents=True, exist_ok=True)


if __name__ == "__main__":

    create_project_directories()

    print("Project directories verified successfully.")