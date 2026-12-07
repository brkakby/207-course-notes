# Written Exercise Answers

Answers to the design questions in the course notes that have no automated
test. These are not submitted to MarkUs; they are my own study notes.

The answers that are diagrams live in their own files:

- Chapter 3, Question 2 -> [vehicles-uml-starter.puml](../plantuml/exercises/vehicles-uml-starter.puml)
- Chapter 8, Question 1 -> [library-uml-starter.puml](../plantuml/exercises/library-uml-starter.puml)

The answer to Chapter 3, Question 1 (UML to Java) is already given in the notes
themselves, in a collapsed section.

---

## Chapter 8, Question 2 - Scenario walk-through

**Scenario:** A member places a hold on an item that is currently on loan.

| # | Step | Responsible class | Collaborators |
|---|------|-------------------|---------------|
| 1 | Identify the member (already logged in with a member number) | `Member` | - |
| 2 | Find the item by its catalogue number | `Catalogue` | `Item` |
| 3 | Can this item be borrowed at all? | calling code | `Borrowable` |
| 4 | Is the item currently on loan? | `Loan` | `Borrowable` |
| 5 | Create the hold | `Member` | `Hold`, `Borrowable` |
| 6 | Remember the hold | `Borrowable` | `Hold` |
| 7 | Confirm to the member | calling code | `Hold` |

### Missing responsibilities the walk-through exposed

Every time the scenario got stuck, a responsibility had to be added to the
diagram. That is exactly what the exercise is for.

- **Step 3.** `Catalogue.findByCatalogueNumber` returns an `Item`, but a hold can
  only be placed on a `Borrowable`. So the calling code has to check whether the
  `Item` it holds really is `Borrowable`. This is the price of the interface
  design: we gained type safety, but a type check has to happen somewhere. The
  alternative would be a second lookup method on `Catalogue`, such as
  `findBorrowable(...)`.
- **Step 4.** I gave `Borrowable` an `isOnLoan()` method, but the item itself
  does not know the answer - the fact lives in the `Loan` object. So there must
  be a way to get from an item to its active loan. That is why the diagram has
  the `Loan "0..1" --> "1" Borrowable` association.
- **Step 6.** Creating the hold is not enough; something has to store it. The
  moment the hold is read is the moment the item is returned, and the object in
  hand at that moment is the item itself. Holds are attached to the item because
  that is the easiest place to find them. Attaching them to the member instead
  would mean scanning every member to answer "who is waiting for this item?"
  when it comes back.
- **New work found on the second pass:** when an item is returned, the next
  member holding it should be notified. The specification does not say this, but
  it is the logical continuation of the scenario - on a real project this is
  where you would go back and ask the customer.

### "Which class should know whether an item is currently on loan?"

**Candidate 1 - the `Item`/`Borrowable` itself** (a `currentLoan` reference or an
`onLoan` flag). You already have the item in hand, so the answer costs one step
and no searching. The price: the same fact is stored in two places (on the item
and in the `Loan`) and the two can drift apart - a classic source of
synchronization bugs. It also means a catalogue record starts carrying
circulation state, putting two responsibilities in one class, which drifts
towards an SRP violation.

**Candidate 2 - `Loan` or a `LoanRegistry`** (the library's loan records). A
single source of truth: being on loan just means an active `Loan` exists, so
there is no separate flag to keep in step. On top of that, history, due dates and
who has the item are all answered from the same place. The price: to ask the
question you need access to the registry and you have to search it, so every
place that needs this fact must carry a reference to it.

**A third candidate is `Member`**, i.e. a list of what each member has borrowed.
I would rule it out: answering "is this item on loan?" would mean scanning every
member, so the question and the data structure point in opposite directions.

**I would choose Candidate 2**, because it is the single source of truth. If
performance really became a problem, a `currentLoan` reference on `Item` could be
kept as a cache - but only if the registry is the only thing allowed to change
it, otherwise the two sources diverge.

---

## Chapter 8, Question 3 - From a user story to a use case

**Name:** Reserve a study room

**Primary actor:** Student

**Preconditions** (stated as facts, not as hidden setup steps):

- The student is signed in.
- The student has selected a room, a date and a time.
- Rooms and their schedules exist in the system.

**Trigger:** The student submits the reservation request.

**Success outcome:** A reservation for the selected room, date and time is
recorded for that student; no other reservation exists for the same room and
time; the student sees a confirmation.

**Main success scenario:**

1. The student submits a reservation request for the selected room, date and
   time.
2. The system verifies that the student's session is valid and that they are
   allowed to book.
3. The system checks that no existing reservation for that room overlaps the
   requested time.
4. The system records the reservation on the student's behalf.
5. The system displays a confirmation showing the room, date and time.

**Extension - 3a. The room is no longer available** (someone else booked it
after the student selected it but before they submitted):

- 3a1. The system does not create a reservation.
- 3a2. The system reports that the room has been taken and offers alternative
  times or rooms.
- 3a3. If the student picks another slot, the scenario restarts from step 1.
- The system's state does not change. What the student observes: a "this time is
  taken" message and the alternatives.

**Second plausible extension - 2a. The student's session has expired:**

- 2a1. The system does not create a reservation.
- 2a2. The system asks the student to sign in again.
- 2a3. If the sign-in succeeds, the scenario continues from step 1.
- The state does not change, because nothing was written.

(A third is possible: *4a - the student already has a reservation in another room
at the same time.* That is rejected too and the state does not change. The
specification does not mention it, so I would add it flagged as an assumption.)

### Checking the draft against the review questions

- **Does it pursue one user goal?** Yes - "reserve one room". "Manage all of my
  bookings" would be an epic, and "build the booking form" an implementation
  task.
- **Are preconditions stated as facts?** Yes. "The student signs in" is not a
  step; "the student is signed in" is a fact. Otherwise every use case would
  repeat the sign-in steps.
- **Is each step an actor action or an observable system responsibility?** Yes:
  "the system checks", "the system records", "the system displays".
- **Are failure paths separated from the success path?** Yes; the extensions are
  separate and each is tied to a specific step of the main flow (3 and 2).
- **Is the success outcome testable?** Yes - the existence of the reservation and
  the absence of an overlap are both directly checkable claims.
- **Does it commit prematurely to UI, classes or database details?** No. There is
  no "button", "table" or "SQL"; step 3 says there is no overlap without saying
  how that is stored.

### A design point worth noticing

The existence of extension 3a implies that the availability check (step 3) and
the recording (step 4) have to happen indivisibly. If there is a gap between
them, two students can claim the same room at the same moment. The
specification's rule that "a room cannot have two reservations at the same time"
is, in other words, a concurrency requirement - the use case does not say how to
solve it, but it makes it visible.
