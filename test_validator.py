from src.data_loader import DataLoader
from src.validator import DataValidator

df = DataLoader.load_csv("data/sample_student_scores.csv")

valid, errors = DataValidator.validate(df)

print("=" * 50)

if valid:
    print("Dataset Validation Successful ✅")

else:
    print("Validation Failed ❌")

    for error in errors:
        print(error)

print("=" * 50)