import { readFileSync, writeFileSync } from "node:fs";
import express from "express";

const HOST = "127.0.0.1";
const PORT = 3000;
const DATA_FILE = new URL("./tasks.json", import.meta.url);
const PRIORITIES = ["LOW", "MEDIUM", "HIGH"];

const readTasks = () => JSON.parse(readFileSync(DATA_FILE, "utf8"));

const writeTasks = (tasks) =>
  writeFileSync(DATA_FILE, `${JSON.stringify(tasks, null, 2)}\n`);

const validateTask = (req, res, next) => {
  const { title, description, priority, completed } = req.body ?? {};
  const isValid =
    typeof title === "string" &&
    title.trim() !== "" &&
    typeof description === "string" &&
    PRIORITIES.includes(priority) &&
    typeof completed === "boolean";

  if (!isValid) {
    return res.status(400).json({ error: "Invalid task" });
  }
  req.task = { title: title.trim(), description, priority, completed };
  next();
};

const app = express();

app.use(express.json());
app.use((req, res, next) => {
  res.on("finish", () => console.log(req.method, req.originalUrl, res.statusCode));
  next();
});

app.get("/tasks", (req, res) => {
  res.json(readTasks());
});

app.post("/tasks", validateTask, (req, res) => {
  const tasks = readTasks();
  const id = Math.max(0, ...tasks.map((task) => task.id)) + 1;
  const created = { id, ...req.task };
  writeTasks([...tasks, created]);
  res.status(201).json(created);
});

app.put("/tasks/:id", validateTask, (req, res) => {
  const id = Number(req.params.id);
  const tasks = readTasks();
  if (!tasks.some((task) => task.id === id)) {
    return res.status(404).json({ error: "Task not found" });
  }
  const updated = { id, ...req.task };
  writeTasks(tasks.map((task) => (task.id === id ? updated : task)));
  res.json(updated);
});

app.delete("/tasks/:id", (req, res) => {
  const id = Number(req.params.id);
  const tasks = readTasks();
  if (!tasks.some((task) => task.id === id)) {
    return res.status(404).json({ error: "Task not found" });
  }
  writeTasks(tasks.filter((task) => task.id !== id));
  res.status(204).end();
});

app.listen(PORT, HOST, () => {
  console.log(`Server running at http://${HOST}:${PORT}`);
});
