from src.data_loader import DataLoader
from src.study_planner import StudyPlanner

df = DataLoader.load_csv("data/sample_student_scores.csv")

student = df.iloc[0]

plan = StudyPlanner.generate_plan(student)

print()

print("Student:", student["Name"])

print("\nWeak Subjects")
print(plan["Weak"])

print("\nModerate Subjects")
print(plan["Moderate"])

print("\nStrong Subjects")
print(plan["Strong"])

print("\nWeekly Plan")

for day, subjects in plan["Schedule"].items():
    print(day, ":", subjects)