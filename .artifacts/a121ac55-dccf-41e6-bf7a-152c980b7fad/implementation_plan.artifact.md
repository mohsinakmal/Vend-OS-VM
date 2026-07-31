# Implementation Plan - Fix SQLiteException (Queries in Update/Delete)

This plan addresses the `SQLiteException: unknown error (code 0 SQLITE_OK[0]): Queries can be performed using SQLiteDatabase query or rawQuery methods only` error. This occurs when a `SELECT` statement is executed through a non-query method like `execSQL`, `update`, or `delete`.

## User Review Required

> [!IMPORTANT]
> The error is likely caused by a redundant or malformed database operation. While the main query methods in `VendingDatabase.java` look correct, I am streamlining the database configuration and ensuring all execution paths are safe.

## Proposed Changes

### [SQLite Database]

#### [MODIFY] [DatabaseHelper.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/DatabaseHelper.java)
- Remove redundant `execSQL("PRAGMA foreign_keys = ON")` in `onOpen`.
- `onConfigure` already handles this via `db.setForeignKeyConstraintsEnabled(true)`, which is the recommended way. Redundant PRAGMA calls on open connections can sometimes cause state conflicts.

#### [MODIFY] [VendingDatabase.java](file:///C:/Users/LIS/Documents/GitHub/Vend-OS-VM/app/src/main/java/com/linkitsoft/vend_os_vm/SqlLiteDb/VendingDatabase.java)
- I will perform a final audit of all `writableDatabase()` calls.
- I will ensure no `SELECT` strings are being generated as part of `where` clauses in `update()` or `delete()`.

## Verification Plan

### Manual Verification
- Deploy the app and navigate through categories and products.
- Perform a simulated purchase (Cart -> Payment -> Dispense) to trigger `OrderMaster` and `OrderChild` operations.
- Monitor Logcat for `SQLiteException`. The absence of the "Queries can be performed using SQLiteDatabase query or rawQuery methods only" error confirms the fix.
