# RescueLink

A Java 17 console simulation of a relief center. Register a beneficiary, queue a request, load a package and follow the delivery through inventory, volunteer shifts and the archive.

This prototype combines the custom structures from [Campus Directory](https://github.com/linabader202008-ai/campus-directory), [Student Service Center](https://github.com/linabader202008-ai/student-service-center) and [Student Grades Manager](https://github.com/linabader202008-ai/student-grades-manager). It uses fictional data and keeps everything in memory. Use sample records only.

## Run the console

From the project folder, with JDK 17 installed:

```sh
javac -d out src/*.java RescueTest.java
java -cp out Main
```

Enter **0** to return from a submenu or exit the main menu. Use **-** for a sample phone number.

| Menu | Actions |
| --- | --- |
| 1 · Beneficiaries | Register, find and list records or trace three tree orders |
| 2 · Aid requests | Create, preview and list requests, search or delete archive entries |
| 3 · Inventory | Review totals, adjust center stock and manage category tags |
| 4 · Distribution | Manage center turns, load and deliver packages from either end |
| 5 · Volunteers | Register volunteers, inspect or advance the rotation |
| 6 · History | Inspect or pop the latest entry, or list all entries newest first |
| 7 · Reports | View stock, pending work, deliveries or a combined report |

## Follow one delivery

Run the [sample session](example.txt) from PowerShell after compilation.

```powershell
Get-Content example.txt | java -cp out Main
```

R501 and R502 arrive first. A critical medical request arrives last and goes to the front of the loading order.

```text
Emergency    R503 Medical × 2  ─┐
                                ├─ Load rear → Deliver front → Archive
Normal       R501 Water × 5    ─┘
             R502 Food × 3
```

| Turn | Request | Center | Volunteer | Local stock |
| --- | --- | --- | --- | --- |
| 1 | R503 | North | Mira | Medical 30 → 28 |
| 2 | R501 | South | Sam | Water 70 → 65 |
| 3 | R502 | Central | Mira | Food 90 → 87 |

The next center is North again. The final totals are **285 water, 227 food, 98 medical, 40 shelter and 65 clothing**.

## How the queues work together

- **Waiting.** Critical (1) precedes high (2). Equal priorities keep arrival order. Normal (3) requests use a separate FIFO queue.
- **Loaded.** Priority decides which request is loaded next. The operator chooses which end to load or deliver. Already loaded packages are never automatically reordered.
- **Delivered.** Only a successful delivery deducts stock, moves both rotations and creates an archive record. If the next center lacks stock, restock it or rotate centers and retry. Removing a log or archive entry does not reverse a delivery.
- **Inventory.** The three centers start with sample stock. Category tags are editable labels. Changing them does not alter the five stock columns.

## Data structures and complexity

[Main](src/Main.java) handles console input. [RescueService](src/RescueService.java) connects the following manual implementations. Times exclude the cost of printing individual field values.

| Structure | Operation | Time and reason |
| --- | --- | --- |
| [1D totals and 2D stock](src/Inventory.java) | Adjust stock | O(1) for two indexed updates |
| [Array bag](src/Bag.java) | Find or remove a tag | O(n) for scanning and shifting |
| [Singly linked archive](src/RequestArchive.java) | Insert / find or delete | O(1) at the head / O(n) by ID |
| [Circular volunteer list](src/VolunteerRing.java) | Advance / register | O(1) to follow a link / O(n) to reject duplicates |
| [History stack](src/Stack.java) | Push, peek or pop | O(1) at the top |
| [Normal queue](src/SimpleQueue.java) | Enqueue or dequeue | O(1) using front and rear references |
| [Circular center queue](src/CircularQueue.java) | Rotate / enqueue | O(1) with modulo indexing / O(n) for duplicate checks |
| [Emergency queue](src/PriorityQueue.java) | Insert / process | O(n) ordered scan / O(1) head removal |
| [Package deque](src/Deque.java) | Add or remove at either end | O(1) with two-way links |
| [Beneficiary tree](src/BinarySearchTree.java) | Search or insert / traverse | O(h + 1) along one path / O(n) to visit every node |

Here **n** is the size of the structure being used and **h** is tree height in edges. A balanced tree gives logarithmic lookup. Sorted insertions can produce a linear chain. Traversal uses O(h + 1) call stack space. The linked structures use O(n) storage each.

For IDs **100, 50, 150, 25, 75, 125, 175**, the root is 100. Internal nodes 50 and 150 lead to four leaves without children. Inorder visits the left subtree, root and right subtree, yielding **25 50 75 100 125 150 175**.

## Run the checks

```sh
java -cp out RescueTest
```

[RescueTest.java](RescueTest.java) checks traversal orders, repeated IDs, FIFO and priority ties, insufficient stock, circular reuse, volunteer rotation, archive deletion and empty or full structures. Expected output: **Passed 39 checks.**

