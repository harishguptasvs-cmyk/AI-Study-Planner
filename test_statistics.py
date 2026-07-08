from src.data_loader import DataLoader
from src.statistics import Statistics

df = DataLoader.load_csv("data/sample_student_scores.csv")

print("=" * 50)

print("Total Students :", Statistics.total_students(df))
print("Average Marks  :", round(Statistics.average_marks(df), 2))
print("Highest Marks  :", Statistics.highest_marks(df))
print("Lowest Marks   :", Statistics.lowest_marks(df))
print("Attendance     :", round(Statistics.average_attendance(df), 2))

subject, score = Statistics.strongest_subject(df)
print("Strongest      :", subject, "-", round(score, 2))

subject, score = Statistics.weakest_subject(df)
print("Weakest        :", subject, "-", round(score, 2))

print("=" * 50)