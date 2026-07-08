from src.data_loader import DataLoader
from src.preprocessor import Preprocessor
from src.ml_model import StudyPlannerModel

df = DataLoader.load_csv("data/sample_student_scores.csv")

pre = Preprocessor()

X = pre.prepare_subject_scores(df)

model = StudyPlannerModel()

labels = model.train(X)

print("=" * 50)

for name, cluster in zip(df["Name"], labels):

    print(f"{name} ---> Cluster {cluster}")

print("=" * 50)