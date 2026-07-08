import pandas as pd
from openpyxl import Workbook
from openpyxl.styles import Font


class ExcelExporter:

    @staticmethod
    def export(student_name, profile, plan, filename):

        wb = Workbook()

        ws = wb.active

        ws.title = "Study Plan"

        title = ws["A1"]
        title.value = "AI Personalized Study Plan"
        title.font = Font(size=18, bold=True)

        ws["A3"] = "Student"
        ws["B3"] = student_name

        ws["A4"] = "Learning Profile"
        ws["B4"] = profile

        row = 6

        ws[f"A{row}"] = "Weak Subjects"
        ws[f"A{row}"].font = Font(bold=True)

        row += 1

        for subject in plan["Weak"]:
            ws[f"A{row}"] = subject
            row += 1

        row += 1

        ws[f"A{row}"] = "Moderate Subjects"
        ws[f"A{row}"].font = Font(bold=True)

        row += 1

        for subject in plan["Moderate"]:
            ws[f"A{row}"] = subject
            row += 1

        row += 1

        ws[f"A{row}"] = "Strong Subjects"
        ws[f"A{row}"].font = Font(bold=True)

        row += 1

        for subject in plan["Strong"]:
            ws[f"A{row}"] = subject
            row += 1

        row += 2

        ws[f"A{row}"] = "Weekly Study Schedule"
        ws[f"A{row}"].font = Font(size=14, bold=True)

        row += 1

        for day, subjects in plan["Schedule"].items():

            ws[f"A{row}"] = day
            ws[f"A{row}"].font = Font(bold=True)

            if len(subjects) == 0:

                ws[f"B{row}"] = "Rest / Revision"

            else:

                ws[f"B{row}"] = ", ".join(subjects)

            row += 1

        wb.save(filename)