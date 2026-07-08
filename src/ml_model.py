from sklearn.cluster import KMeans
import numpy as np


class StudyPlannerModel:

    PROFILE_NAMES = {
        0: "📘 Consistent Learner",
        1: "🏆 High Performer",
        2: "📚 Needs Revision"
    }

    def __init__(self):

        self.model = KMeans(
            n_clusters=3,
            random_state=42,
            n_init=10
        )

    def train(self, X):

        self.model.fit(X)

        centers = self.model.cluster_centers_.mean(axis=1)

        order = np.argsort(centers)

        self.profile_map = {
            order[0]: "📚 Needs Revision",
            order[1]: "📘 Consistent Learner",
            order[2]: "🏆 High Performer"
        }

    def predict_profile(self, X):

        cluster = self.model.predict(X)[0]

        return self.profile_map[cluster]