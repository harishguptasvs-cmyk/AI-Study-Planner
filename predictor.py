"""
AI Study Planner
Predictor Module
"""

from src.preprocessor import Preprocessor
from src.ml_model import StudyPlannerModel


class Predictor:

    def __init__(self):

        self.preprocessor = Preprocessor()
        self.model = StudyPlannerModel()

    def train(self, df):

        X = self.preprocessor.prepare_subject_scores(df)

        self.model.train(X)

        return X

    def predict_student(self, df, student_name):

        X = self.preprocessor.prepare_subject_scores(df)

        self.model.train(X)

        index = df[df["Name"] == student_name].index[0]

        sample = X[index].reshape(1, -1)

        return self.model.predict_profile(sample)