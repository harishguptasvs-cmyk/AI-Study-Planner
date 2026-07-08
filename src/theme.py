"""
=========================================================
AI-Powered Personalized Study Plan Generator
Theme Module

This module contains the Streamlit page configuration
and custom CSS loader.
=========================================================
"""

from pathlib import Path
import streamlit as st

from src.config import AppConfig


def setup_page() -> None:
    """
    Configure the Streamlit page.
    """

    st.set_page_config(
        page_title=AppConfig.DEFAULT_PAGE_TITLE,
        page_icon=AppConfig.PAGE_ICON,
        layout=AppConfig.LAYOUT,
        initial_sidebar_state="expanded"
    )


def load_css() -> None:
    """
    Loads custom CSS if available.
    """

    css_path = Path(AppConfig.ASSETS_DIR) / "styles.css"

    if css_path.exists():
        with open(css_path, "r", encoding="utf-8") as css_file:
            st.markdown(
                f"<style>{css_file.read()}</style>",
                unsafe_allow_html=True
            )