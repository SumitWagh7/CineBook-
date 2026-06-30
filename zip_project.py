import os
import zipfile

def zip_project():
    project_root = "d:/Movie Bookking project"
    output_zip = os.path.join(project_root, "movie_ticket_booking_system.zip")

    exclude_folders = {
        "node_modules", "target", ".git", ".angular", ".idea",
        ".vscode", ".settings", "bin", "tmp", ".system_generated",
        ".gemini", "brain"
    }
    exclude_extensions = {".zip", ".pyc"}

    print("Starting compression...")
    zip_count = 0

    with zipfile.ZipFile(output_zip, 'w', zipfile.ZIP_DEFLATED) as zip_file:
        for root, dirs, files in os.walk(project_root):

            dirs[:] = [d for d in dirs if d not in exclude_folders]

            if "movie_ticket_booking_system.zip" in files:
                files.remove("movie_ticket_booking_system.zip")

            for file in files:
                _, ext = os.path.splitext(file)
                if ext.lower() in exclude_extensions:
                    continue

                full_path = os.path.join(root, file)

                rel_path = os.path.relpath(full_path, project_root)

                path_parts = rel_path.split(os.sep)
                if any(part in exclude_folders for part in path_parts):
                    continue

                zip_file.write(full_path, rel_path)
                zip_count += 1

    print(f"ZIP package finished successfully! Added {zip_count} files.")
    print(f"Saved at: {output_zip}")

zip_project()
