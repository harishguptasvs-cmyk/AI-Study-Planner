from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph


class PDFExporter:

    @staticmethod
    def export(student_name, profile, plan, filename):

        doc = SimpleDocTemplate(filename)

        styles = getSampleStyleSheet()

        story = []

        story.append(
            Paragraph(
                f"<b>AI Personalized Study Plan</b>",
                styles["Heading1"]
            )
        )

        story.append(
            Paragraph(
                f"Student : {student_name}",
                styles["Heading2"]
            )
        )

        story.append(
            Paragraph(
                f"Learning Profile : {profile}",
                styles["Heading2"]
            )
        )

        story.append(
            Paragraph(
                "<b>Weak Subjects</b>",
                styles["Heading2"]
            )
        )

        for subject in plan["Weak"]:

            story.append(
                Paragraph(subject, styles["BodyText"])
            )

        story.append(
            Paragraph(
                "<b>Moderate Subjects</b>",
                styles["Heading2"]
            )
        )

        for subject in plan["Moderate"]:

            story.append(
                Paragraph(subject, styles["BodyText"])
            )

        story.append(
            Paragraph(
                "<b>Strong Subjects</b>",
                styles["Heading2"]
            )
        )

        for subject in plan["Strong"]:

            story.append(
                Paragraph(subject, styles["BodyText"])
            )

        story.append(
            Paragraph(
                "<b>Weekly Schedule</b>",
                styles["Heading2"]
            )
        )

        for day, subjects in plan["Schedule"].items():

            story.append(
                Paragraph(
                    f"<b>{day}</b>",
                    styles["BodyText"]
                )
            )

            if len(subjects) == 0:

                story.append(
                    Paragraph(
                        "Rest / Revision",
                        styles["BodyText"]
                    )
                )

            else:

                for subject in subjects:

                    story.append(
                        Paragraph(
                            subject,
                            styles["BodyText"]
                        )
                    )

        doc.build(story)