from src.data_loader import DataLoader

df = DataLoader.load_csv("data/sample_student_scores.csv")

print("=" * 50)
print("Dataset Loaded Successfully")
print("=" * 50)

print(df.head())

print()

print("Rows and Columns")
print(DataLoader.get_shape(df))

print()

print("Columns")
print(DataLoader.get_columns(df))