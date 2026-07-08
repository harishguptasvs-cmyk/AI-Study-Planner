"""
AI Study Planner
Preprocessing Module
"""

import pandas as pd
from sklearn.preprocessing import StandardScaler


class Preprocessor:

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

    def __init__(self):

        self.scaler = StandardScaler()

    def prepare_subject_scores(self, df: pd.DataFrame):

        X = df[self.SUBJECTS]

        X_scaled = self.scaler.fit_transform(X)

        return X_scaled