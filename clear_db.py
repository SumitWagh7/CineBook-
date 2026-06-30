import subprocess
import sys

try:
    import mysql.connector
except ImportError:
    print("Installing MySQL connector...")
    subprocess.check_call([sys.executable, "-m", "pip", "install", "mysql-connector-python"])
    import mysql.connector

def truncate_database():
    try:
        conn = mysql.connector.connect(
            host="localhost",
            user="root",
            password="sumit",
            database="movie_booking_db"
        )
        cursor = conn.cursor()

        cursor.execute("SET FOREIGN_KEY_CHECKS = 0;")

        tables = ["payments", "reviews", "fraud_logs", "seats", "bookings", "shows", "movies", "screens", "theaters", "users"]
        for table in tables:
            try:
                cursor.execute(f"TRUNCATE TABLE {table};")
                print(f"Truncated table: {table}")
            except Exception as e:
                print(f"Could not truncate {table}: {e}")

        cursor.execute("SET FOREIGN_KEY_CHECKS = 1;")
        conn.commit()
        cursor.close()
        conn.close()
        print("Database truncated successfully.")
    except Exception as e:
        print("Failed to truncate database: ", e)

truncate_database()
