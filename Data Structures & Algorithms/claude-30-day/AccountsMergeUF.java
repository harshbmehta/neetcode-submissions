/*
You are given a list of accounts where each element accounts[i] is a list of strings, where the first element accounts[i][0] is a name, and the rest of the elements are emails representing emails of the account.

Now, we would like to merge these accounts. Two accounts definitely belong to the same person if there is some common email to both accounts. Note that even if two accounts have the same name, they may belong to different people as people could have the same name. A person can have any number of accounts initially, but all of their accounts definitely have the same name.

After merging the accounts, return the accounts in the following format: the first element of each account is the name, and the rest of the elements are emails in sorted order. The accounts themselves can be returned in any order.

Input: accounts = [["John","johnsmith@mail.com","john_newyork@mail.com"],["John","johnsmith@mail.com","john00@mail.com"],["Mary","mary@mail.com"],["John","johnnybravo@mail.com"]]
Output: [["John","john00@mail.com","john_newyork@mail.com","johnsmith@mail.com"],["Mary","mary@mail.com"],["John","johnnybravo@mail.com"]]
Explanation:
The first and second John's are the same person as they have the common email "johnsmith@mail.com".
The third John and Mary are different people as none of their email addresses are used by other accounts.
We could return these lists in any order, for example the answer [['Mary', 'mary@mail.com'], ['John', 'johnnybravo@mail.com'], 
['John', 'john00@mail.com', 'john_newyork@mail.com', 'johnsmith@mail.com']] would still be accepted.

 */

import java.util.*;

public class AccountsMergeUF {
    public List<List<String>> accountsMerge(List<List<String>> accounts) {
        Map<String, Integer> emailToAccountId = new HashMap<>();
        UnionFind uf = new UnionFind(accounts.size());
        for(int i=0;i<accounts.size();i++) {
            List<String> emails = accounts.get(i);
            for(int j=1;j<emails.size();j++) {
                Integer prevAccountId = emailToAccountId.putIfAbsent(emails.get(j), i);
                if(prevAccountId!=null) {
                    uf.union(i, prevAccountId);
                }
            }
        }

        Map<Integer, List<String>> rootIdEmails = new HashMap<>();
        for(Map.Entry<String, Integer> entry: emailToAccountId.entrySet()) {
            String email = entry.getKey();
            Integer rootId = uf.find(entry.getValue());
            rootIdEmails.computeIfAbsent(rootId, k -> new ArrayList<>()).add(email);
        }

        List<List<String>> merged = new ArrayList<>();
        for(Map.Entry<Integer, List<String>> entry: rootIdEmails.entrySet()) {
            List<String> emails = entry.getValue();
            Integer rootIdx = entry.getKey();
            Collections.sort(emails);
            List<String> res = new ArrayList<>();
            res.add(accounts.get(rootIdx).get(0));
            res.addAll(emails);
            merged.add(res);
        }

        return merged;
    }

    private static class UnionFind {
        int parents[];
        int size[];
        int components;

        UnionFind(int n) {
            this.components = n;
            this.parents = new int[n];
            this.size = new int[n];

            for(int i=0;i<n;i++) {
                parents[i] = i;
                size[i] = 1;
            }
        }

        public int find(int n) {
            if(parents[n] != n) parents[n] = find(parents[n]);

            return parents[n];
        }

        public boolean union(int a, int b) {
            int ra = find(a);
            int rb = find(b);

            if(ra == rb) return false;

            if(size[ra]>size[rb]) {
                parents[rb] = ra;
                size[ra] += size[rb];
            } else {
                parents[ra] = rb;
                size[rb] += size[ra];
            }
            components--;
            return true;
        }
    }
}
