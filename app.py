"""
=========================================================
AI-Powered Personalized Study Plan Generator
Main Streamlit Application
=========================================================
"""

import streamlit as st

from src.theme import setup_page, load_css
from src.data_loader import DataLoader
from src.validator import DataValidator
from src.statistics import Statistics
from src.charts import Charts
from src.study_planner import StudyPlanner
from src.preprocessor import Preprocessor
from src.ml_model import StudyPlannerModel

# --------------------------------------------------
# Page Setup
# --------------------------------------------------

setup_page()
load_css()

st.set_page_config(
    page_title="AI Study Planner",
    page_icon="📚",
    layout="wide"
)

st.title("📚 AI-Powered Personalized Study Plan Generator")

st.markdown(
    """
Generate a personalized study plan using
Machine Learning (K-Means) and Rule-Based AI.
"""
)

st.divider()

# --------------------------------------------------
# Upload Dataset
# --------------------------------------------------

uploaded_file = st.file_uploader(
    "📂 Upload Student CSV",
    type=["csv"]
)

if uploaded_file is not None:

    df = DataLoader.load_csv(uploaded_file)

    st.success("Dataset Uploaded Successfully ✅")

else:

    df = DataLoader.load_csv(
        "data/sample_student_scores.csv"
    )

    st.info("Using Sample Dataset")

# --------------------------------------------------
# Validate Dataset
# --------------------------------------------------

valid, errors = DataValidator.validate(df)

if not valid:

    st.error("Dataset Validation Failed")

    for error in errors:

        st.write(error)

    st.stop()

st.success("Dataset Validation Successful")

st.divider()

# --------------------------------------------------
# Dashboard
# --------------------------------------------------

st.header("📊 Dashboard")

c1, c2, c3, c4, c5 = st.columns(5)

with c1:

    st.metric(
        "Students",
        Statistics.total_students(df)
    )

with c2:

    st.metric(
        "Average",
        round(
            Statistics.average_marks(df),
            2
        )
    )

with c3:

    st.metric(
        "Highest",
        Statistics.highest_marks(df)
    )

with c4:

    st.metric(
        "Lowest",
        Statistics.lowest_marks(df)
    )

with c5:

    st.metric(
        "Attendance",
        f"{Statistics.average_attendance(df):.2f}%"
    )

st.divider()

# --------------------------------------------------
# Strongest & Weakest
# --------------------------------------------------

strong_subject, strong_score = Statistics.strongest_subject(df)

weak_subject, weak_score = Statistics.weakest_subject(df)

left, right = st.columns(2)

with left:

    st.success(
        f"🏆 Strongest Subject : {strong_subject} ({strong_score:.2f})"
    )

with right:

    st.warning(
        f"📉 Weakest Subject : {weak_subject} ({weak_score:.2f})"
    )

st.divider()

# --------------------------------------------------
# Charts
# --------------------------------------------------

st.header("📈 Analytics Dashboard")

col1, col2 = st.columns(2)

with col1:

    st.plotly_chart(
        Charts.subject_average_chart(df),
        use_container_width=True
    )

with col2:

    st.plotly_chart(
        Charts.attendance_chart(df),
        use_container_width=True
    )

st.plotly_chart(
    Charts.student_average_chart(df),
    use_container_width=True
)

st.divider()

# --------------------------------------------------
# Student Selection
# --------------------------------------------------

student_names = df["Name"].tolist()

selected_student = st.selectbox(
    "👨‍🎓 Select Student",
    student_names
)

student = df[
    df["Name"] == selected_student
].iloc[0]

# --------------------------------------------------
# Machine Learning
# --------------------------------------------------

pre = Preprocessor()

X = pre.prepare_subject_scores(df)

model = StudyPlannerModel()

model.train(X)

student_index = df[
    df["Name"] == selected_student
].index[0]

student_scaled = X[
    student_index
].reshape(1, -1)

profile = model.predict_profile(student_scaled)

st.header("🤖 AI Learning Profile")

st.success(profile)

st.divider()

# --------------------------------------------------
# AI Study Plan
# --------------------------------------------------

st.header("🤖 AI Personalized Study Plan")

plan = StudyPlanner.generate_plan(student)

col1, col2, col3 = st.columns(3)

with col1:

    st.subheader("🔴 Weak Subjects")

    if len(plan["Weak"]) == 0:

        st.success("None")

    else:

        for subject in plan["Weak"]:

            st.write("📕", subject)

with col2:

    st.subheader("🟡 Moderate Subjects")

    if len(plan["Moderate"]) == 0:

        st.success("None")

    else:

        for subject in plan["Moderate"]:

            st.write("📙", subject)

with col3:

    st.subheader("🟢 Strong Subjects")

    if len(plan["Strong"]) == 0:

        st.success("None")

    else:

        for subject in plan["Strong"]:

            st.write("📗", subject)

st.divider()

# --------------------------------------------------
# Weekly Schedule
# --------------------------------------------------

st.header("📅 Weekly Study Schedule")

for day, subjects in plan["Schedule"].items():

    with st.expander(day, expanded=False):

        if len(subjects) == 0:

            st.info("Rest / Revision")

        else:

            for subject in subjects:

                st.write(f"📘 {subject}")

st.divider()

# --------------------------------------------------
# Dataset Preview
# --------------------------------------------------

st.header("📋 Dataset Preview")

st.dataframe(
    df,
    use_container_width=True,
    hide_index=True
)

st.divider()

# --------------------------------------------------
# Subject Average Table
# --------------------------------------------------

st.header("📚 Subject Averages")

subject_avg = Statistics.subject_average(df)

st.dataframe(
    subject_avg.rename("Average Marks"),
    use_container_width=True
)

st.divider()

# --------------------------------------------------
# Footer
# --------------------------------------------------

st.caption(
    "AI-Powered Personalized Study Plan Generator | "
    "Machine Learning + Rule-Based AI | Built with Streamlit"
)