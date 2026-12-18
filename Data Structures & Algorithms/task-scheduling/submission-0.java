class Solution {
    public int leastInterval(char[] tasks, int n) {
        int [] count = new int[26];
        for(char task:tasks) {
            count[task - 'A']++;
        }

        PriorityQueue<Integer> pque = new PriorityQueue<>(Collections.reverseOrder());
        for(int cnt: count) {
            if(cnt>0) {
                pque.offer(cnt);
            }
        }

        Queue<int[]> taskQueue = new LinkedList<>();
        int time=0;

        while(!pque.isEmpty() || !taskQueue.isEmpty()) {
            time++;

            if (pque.isEmpty()) {
                time = taskQueue.peek()[1];
            } else {
            int cnt = pque.poll() - 1;
            if (cnt > 0) {
                taskQueue.add(new int[]{cnt, time + n});
            }}

            if(!taskQueue.isEmpty() && taskQueue.peek()[1] == time) {
                pque.offer(taskQueue.poll()[0]);
            }
        }
        return time;
    }
}
