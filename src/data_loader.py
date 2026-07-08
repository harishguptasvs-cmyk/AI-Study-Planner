"""
=========================================================
AI-Powered Personalized Study Plan Generator
Data Loader Module

Author : Harish Gupta
Version : 1.0.0

Loads CSV datasets for the application.
=========================================================
"""

from pathlib import Path
import pandas as pd


class DataLoader:
    """
    Handles loading CSV datasets.
    """

    @staticmethod
    def load_csv(file_path: str | Path) -> pd.DataFrame:
        """
        Load a CSV file.

        Parameters
        ----------
        file_path : str | Path
            Path of the CSV file.

        Returns
        -------
        pandas.DataFrame
        """

        return pd.read_csv(file_path)

    @staticmethod
    def get_shape(df: pd.DataFrame) -> tuple:
        """
        Returns dataset shape.
        """

        return df.shape

    @staticmethod
    def get_columns(df: pd.DataFrame) -> list:
        """
        Returns column names.
        """

        return df.columns.tolist()

    @staticmethod
    def get_data_types(df: pd.DataFrame) -> pd.Series:
        """
        Returns data types.
        """

        return df.dtypes