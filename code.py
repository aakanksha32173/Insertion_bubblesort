import csv
import sys

# ---- NODE & LINKEDLIST CLASSES ----

class Node:
    def __init__(self, data):
        self.data = data
        self.next = None

class LinkedList:
    def __init__(self):
        self.head = None
    
    # Append node at end
    def append(self, data):
        new_node = Node(data)
        if not self.head:
            self.head = new_node
            return
        cur = self.head
        while cur.next:
            cur = cur.next
        cur.next = new_node

    # Load data list (list of dicts)
    @classmethod
    def from_list(cls, data_list):
        ll = cls()
        for item in data_list:
            ll.append(item)
        return ll
    
    # Convert to list
    def to_list(self):
        result = []
        cur = self.head
        while cur:
            result.append(cur.data)
            cur = cur.next
        return result

    # Print first n nodes for debug
    def print(self, n=10):
        cur, c = self.head, 0
        while cur and c < n:
            print(cur.data)
            cur = cur.next
            c += 1

# ---- CSV LOADING ----

def load_csv(filename):
    rows = []
    with open(filename, newline='', encoding='utf-8') as f:
        reader = csv.DictReader(f)
        for row in reader:
            rows.append(row)
    return rows

# ---- BUBBLE SORT ----

def bubble_sort(ll, key):
    if not ll.head or not ll.head.next:
        return ll
    changed = True
    while changed:
        changed = False
        prev = None
        cur = ll.head
        next = cur.next
        while next:
            if cur.data[key] > next.data[key]:
                changed = True
                # Swap logic
                if prev:
                    prev.next = next
                else:
                    ll.head = next
                cur.next = next.next
                next.next = cur

                prev = next
                next = cur.next
            else:
                prev = cur
                cur = next
                next = next.next
    return ll

# ---- INSERTION SORT ----

def insertion_sort(ll, key):
    sorted_head = None
    cur = ll.head
    while cur:
        next_node = cur.next
        sorted_head = sorted_insert(sorted_head, cur, key)
        cur = next_node
    ll.head = sorted_head
    return ll

def sorted_insert(head, node, key):
    if head is None or node.data[key] < head.data[key]:
        node.next = head
        return node
    cur = head
    while cur.next and cur.next.data[key] < node.data[key]:
        cur = cur.next
    node.next = cur.next
    cur.next = node
    return head

# ---- CSV EXPORT VIA RECURSION ----

def export_ll_to_csv_rec(ll, filename, fieldnames):
    with open(filename, 'w', newline='', encoding='utf-8') as f:
        writer = csv.DictWriter(f, fieldnames=fieldnames)
        writer.writeheader()
        export_rec(writer, ll.head, fieldnames)

def export_rec(writer, node, fieldnames):
    if node:
        writer.writerow(node.data)
        export_rec(writer, node.next, fieldnames)

# ---- MAIN PROGRAM ----

def main():
    # Change file path as needed
    input_file = 'student-data.csv'
    
    print(f'Loading CSV from {input_file} ...')
    rows = load_csv(input_file)
    fieldnames = rows[0].keys()
    print(f'Loaded {len(rows)} records.')

    # Load into memory database (linked list)
    db = LinkedList.from_list(rows)
    
    # User chooses sorting key and algorithm
    print(f"\nAvailable columns: {list(fieldnames)}")
    key = input('Enter column name to sort by: ').strip()
    algo = input('Choose sorting algorithm (bubble/insertion): ').strip().lower()

    if key not in fieldnames:
        print("Invalid key.")
        return

    # Perform sorting
    if algo == 'bubble':
        bubble_sort(db, key)
        out_file = "students_bubble_sorted.csv"
    elif algo == 'insertion':
        insertion_sort(db, key)
        out_file = "students_insertion_sorted.csv"
    else:
        print("Invalid algorithm.")
        return

    # Export to CSV recursively
    export_ll_to_csv_rec(db, out_file, fieldnames)
    print(f"Data sorted by '{key}' using {algo} sort and exported to {out_file}")

    # Optional: print some output for verification
    print("\nFirst 5 sorted rows:")
    c, cur = 0, db.head
    while cur and c < 5:
        print(cur.data)
        cur = cur.next
        c += 1

if __name__ == '__main__':
    main()
